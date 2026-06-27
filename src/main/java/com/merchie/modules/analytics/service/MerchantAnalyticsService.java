package com.merchie.modules.analytics.service;

import com.merchie.api.model.GetMerchantAnalyticsOverview200ResponseData;
import com.merchie.api.model.GetMerchantRevenueChart200ResponseData;
import com.merchie.api.model.GetMerchantRevenueChart200ResponseDataDataPointsInner;
import com.merchie.api.model.GetTopProducts200ResponseDataInner;
import com.merchie.api.model.OrderSummary;
import com.merchie.modules.analytics.repository.AnalyticsOrderRepository;
import com.merchie.modules.analytics.repository.AnalyticsProductRepository;
import com.merchie.modules.customers.entity.CustomerEntity;
import com.merchie.modules.customers.repository.CustomerRepository;
import com.merchie.modules.orders.service.OrderService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Read-only dashboard analytics over the current tenant's database. Owns no tables:
 * it aggregates the existing Orders/Products/Customers data via the narrow
 * {@link AnalyticsOrderRepository}/{@link AnalyticsProductRepository} projections,
 * reuses {@link CustomerRepository} for customer counts, and {@link OrderService}
 * for the recent-orders widget. All windows are computed in UTC, matching the date
 * filters elsewhere in the codebase.
 */
@Service
public class MerchantAnalyticsService {

    private static final ZoneOffset Z = ZoneOffset.UTC;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private final AnalyticsOrderRepository orders;
    private final AnalyticsProductRepository products;
    private final CustomerRepository customers;
    private final OrderService orderService;

    public MerchantAnalyticsService(AnalyticsOrderRepository orders, AnalyticsProductRepository products,
                                    CustomerRepository customers, OrderService orderService) {
        this.orders = orders;
        this.products = products;
        this.customers = customers;
        this.orderService = orderService;
    }

    @Transactional(readOnly = true)
    public GetMerchantAnalyticsOverview200ResponseData overview() {
        LocalDate today = LocalDate.now(Z);
        OffsetDateTime startToday = startOfDay(today);
        OffsetDateTime startTomorrow = startOfDay(today.plusDays(1));
        OffsetDateTime startYesterday = startOfDay(today.minusDays(1));
        OffsetDateTime weekStart = startOfDay(today.minusDays(6));
        OffsetDateTime monthStart = startOfDay(today.minusDays(29));
        OffsetDateTime prevMonthStart = startOfDay(today.minusDays(59));

        double revenueThisMonth = revenue(monthStart, startTomorrow);
        double revenuePrevMonth = revenue(prevMonthStart, monthStart);
        int ordersToday = (int) orders.countOrders(startToday, startTomorrow);
        int ordersYesterday = (int) orders.countOrders(startYesterday, startToday);

        return new GetMerchantAnalyticsOverview200ResponseData()
                .revenueToday(round(revenue(startToday, startTomorrow)))
                .revenueThisWeek(round(revenue(weekStart, startTomorrow)))
                .revenueThisMonth(round(revenueThisMonth))
                .revenueChangePct(round(changePct(revenueThisMonth, revenuePrevMonth)))
                .ordersToday(ordersToday)
                .ordersYesterday(ordersYesterday)
                .ordersDelta(ordersToday - ordersYesterday)
                .totalCustomers(customers.count())
                .newCustomersThisWeek((int) customers.count(createdAtFrom(weekStart)))
                .activeProducts((int) products.countActiveProducts())
                .outOfStockProducts((int) products.countOutOfStockProducts());
    }

    @Transactional(readOnly = true)
    public GetMerchantRevenueChart200ResponseData revenueChart(String period, boolean compareWithPrevious) {
        boolean monthly = "12m".equals(period);
        LocalDate today = LocalDate.now(Z);

        List<String> buckets = monthly ? monthBuckets(today, 12) : dayBuckets(today, daysFor(period));
        OffsetDateTime end = startOfDay(today.plusDays(1));
        OffsetDateTime start = monthly
                ? startOfDay(firstOfMonth(today).minusMonths(11))
                : startOfDay(today.minusDays(daysFor(period) - 1));

        List<GetMerchantRevenueChart200ResponseDataDataPointsInner> points =
                bucketize(buckets, start, end, monthly);
        double totalRevenue = points.stream().mapToDouble(p -> nz(p.getRevenue())).sum();

        GetMerchantRevenueChart200ResponseData data = new GetMerchantRevenueChart200ResponseData()
                .totalRevenue(round(totalRevenue))
                .dataPoints(points);

        // Previous, equal-length window — always computed for changePct; only echoed when asked.
        long spanDays = java.time.temporal.ChronoUnit.DAYS.between(start.toLocalDate(), end.toLocalDate());
        OffsetDateTime prevStart = monthly ? startOfDay(start.toLocalDate().minusMonths(12)) : start.minusDays(spanDays);
        List<String> prevBuckets = monthly
                ? monthBuckets(today.minusMonths(12), 12)
                : dayBuckets(today.minusDays(spanDays), daysFor(period));
        List<GetMerchantRevenueChart200ResponseDataDataPointsInner> prevPoints =
                bucketize(prevBuckets, prevStart, start, monthly);
        double prevTotal = prevPoints.stream().mapToDouble(p -> nz(p.getRevenue())).sum();
        data.changePct(round(changePct(totalRevenue, prevTotal)));
        if (compareWithPrevious) {
            data.previousPeriodDataPoints(prevPoints);
        }
        return data;
    }

    @Transactional(readOnly = true)
    public List<GetTopProducts200ResponseDataInner> topProducts(String period, int limit) {
        LocalDate today = LocalDate.now(Z);
        OffsetDateTime start = startOfDay(today.minusDays(daysFor(period) - 1));
        OffsetDateTime end = startOfDay(today.plusDays(1));

        List<Object[]> rows = orders.topProducts(start, end, PageRequest.of(0, limit));
        List<GetTopProducts200ResponseDataInner> result = new ArrayList<>(rows.size());
        int rank = 1;
        for (Object[] r : rows) {
            UUID productId = (UUID) r[0];
            String title = (String) r[1];
            long units = r[2] != null ? ((Number) r[2]).longValue() : 0;
            double revenue = r[3] != null ? ((Number) r[3]).doubleValue() : 0;
            result.add(new GetTopProducts200ResponseDataInner()
                    .productId(productId)
                    .title(title)
                    .primaryImageUrl(primaryImageUrl(productId))
                    .unitsSold((int) units)
                    .revenueEgp(round(revenue))
                    .rank(rank++));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<OrderSummary> recentOrders() {
        return orderService.list(0, 10, null, null, null, null, null, null).getContent();
    }

    // ---- helpers -------------------------------------------------------------

    private double revenue(OffsetDateTime start, OffsetDateTime end) {
        return nz(orders.sumRevenue(start, end));
    }

    /** Builds zero-filled buckets in order, then folds the order rows into them. */
    private List<GetMerchantRevenueChart200ResponseDataDataPointsInner> bucketize(
            List<String> bucketKeys, OffsetDateTime start, OffsetDateTime end, boolean monthly) {
        Map<String, Double> sums = new LinkedHashMap<>();
        for (String key : bucketKeys) {
            sums.put(key, 0.0);
        }
        for (Object[] row : orders.revenueRows(start, end)) {
            OffsetDateTime at = (OffsetDateTime) row[0];
            double total = row[1] != null ? ((Number) row[1]).doubleValue() : 0;
            String key = keyFor(at, monthly);
            sums.computeIfPresent(key, (k, v) -> v + total);
        }
        List<GetMerchantRevenueChart200ResponseDataDataPointsInner> points = new ArrayList<>(sums.size());
        sums.forEach((key, value) -> points.add(
                new GetMerchantRevenueChart200ResponseDataDataPointsInner().date(key).revenue(round(value))));
        return points;
    }

    private String primaryImageUrl(UUID productId) {
        List<String> urls = products.findImageUrls(productId, PageRequest.of(0, 1));
        return urls.isEmpty() ? null : urls.get(0);
    }

    private static String keyFor(OffsetDateTime at, boolean monthly) {
        LocalDate d = at.withOffsetSameInstant(Z).toLocalDate();
        return monthly ? d.format(MONTH) : d.format(DAY);
    }

    private static List<String> dayBuckets(LocalDate today, int days) {
        List<String> keys = new ArrayList<>(days);
        for (int i = days - 1; i >= 0; i--) {
            keys.add(today.minusDays(i).format(DAY));
        }
        return keys;
    }

    private static List<String> monthBuckets(LocalDate today, int months) {
        LocalDate first = firstOfMonth(today);
        List<String> keys = new ArrayList<>(months);
        for (int i = months - 1; i >= 0; i--) {
            keys.add(first.minusMonths(i).format(MONTH));
        }
        return keys;
    }

    private static LocalDate firstOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    private static int daysFor(String period) {
        if (period == null) {
            return 30;
        }
        return switch (period) {
            case "7d" -> 7;
            case "90d" -> 90;
            default -> 30;
        };
    }

    private static Specification<CustomerEntity> createdAtFrom(OffsetDateTime start) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), start);
    }

    private static OffsetDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay().atOffset(Z);
    }

    private static double changePct(double current, double previous) {
        if (previous == 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        return ((current - previous) / previous) * 100.0;
    }

    private static double nz(Double value) {
        return value != null ? value : 0.0;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
