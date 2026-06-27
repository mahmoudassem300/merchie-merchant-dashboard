package com.merchie.modules.analytics.repository;

import com.merchie.modules.orders.entity.OrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Read-only aggregate queries over the tenant's orders for the dashboard. This is a
 * deliberately narrow {@link Repository} (not a full CRUD {@link
 * org.springframework.data.jpa.repository.JpaRepository}) — Analytics never writes,
 * and it owns no tables of its own; it aggregates the existing Orders tables.
 * Cancelled orders are excluded from revenue/units; order <em>counts</em> include
 * every order placed in the window (cancellation is a later action).
 */
public interface AnalyticsOrderRepository extends Repository<OrderEntity, UUID> {

    /** Sum of order totals (excluding cancelled) in {@code [start, end)}; {@code null} when none. */
    @Query("""
            select sum(o.total) from OrderEntity o
            where o.status <> 'cancelled' and o.createdAt >= :start and o.createdAt < :end
            """)
    Double sumRevenue(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    /** Count of orders placed in {@code [start, end)} (all statuses). */
    @Query("""
            select count(o) from OrderEntity o
            where o.createdAt >= :start and o.createdAt < :end
            """)
    long countOrders(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    /** {@code [createdAt, total]} rows (excluding cancelled) in {@code [start, end)} for chart bucketing. */
    @Query("""
            select o.createdAt, o.total from OrderEntity o
            where o.status <> 'cancelled' and o.createdAt >= :start and o.createdAt < :end
            """)
    List<Object[]> revenueRows(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);

    /**
     * Best-selling products in {@code [start, end)} as {@code [productId, title,
     * sum(quantity), sum(total)]}, ordered by revenue desc. Limit via {@link Pageable}.
     */
    @Query("""
            select li.productId, li.title, sum(li.quantity), sum(li.total)
            from OrderLineItemEntity li
            where li.productId is not null and li.order.status <> 'cancelled'
              and li.order.createdAt >= :start and li.order.createdAt < :end
            group by li.productId, li.title
            order by sum(li.total) desc
            """)
    List<Object[]> topProducts(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end,
                               Pageable pageable);
}
