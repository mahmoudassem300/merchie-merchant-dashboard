package com.merchie.modules.orders.service;

import com.merchie.api.model.AddOrderNoteRequest;
import com.merchie.api.model.CancelOrderRequest;
import com.merchie.api.model.FinancialStatus;
import com.merchie.api.model.FulfillOrderRequest;
import com.merchie.api.model.FulfillmentStatus;
import com.merchie.api.model.OrderDetail;
import com.merchie.api.model.OrderStatus;
import com.merchie.api.model.OrderSummary;
import com.merchie.api.model.RefundOrderRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.csv.CsvWriter;
import com.merchie.email.EmailService;
import com.merchie.modules.orders.entity.FulfillmentEntity;
import com.merchie.modules.orders.entity.OrderEntity;
import com.merchie.modules.orders.entity.OrderLineItemEntity;
import com.merchie.modules.orders.entity.OrderTimelineEntity;
import com.merchie.modules.orders.mapper.OrderMapper;
import com.merchie.modules.orders.repository.OrderRepository;
import com.merchie.modules.inventory.service.InventoryService;
import com.merchie.security.AuthenticatedMerchant;
import com.merchie.security.SecurityUtils;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Order management against the current tenant's database. Orders are not created
 * here (they originate from the storefront checkout); this service lists/reads them
 * and applies merchant actions (fulfill/refund/cancel/note), each of which appends
 * an order-timeline entry. {@code notifyCustomer} flags dispatch an email via
 * {@link EmailService}; {@code restock} on refund/cancel returns line-item quantities
 * to stock via {@link InventoryService}. Mapping happens inside these transactions.
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final OrderMapper mapper;
    private final EmailService emailService;
    private final InventoryService inventoryService;

    public OrderService(OrderRepository orders, OrderMapper mapper, EmailService emailService,
                        InventoryService inventoryService) {
        this.orders = orders;
        this.mapper = mapper;
        this.emailService = emailService;
        this.inventoryService = inventoryService;
    }

    @Transactional(readOnly = true)
    public Page<OrderSummary> list(int page, int size, String search, OrderStatus status,
                                   FinancialStatus financialStatus, FulfillmentStatus fulfillmentStatus,
                                   LocalDate startDate, LocalDate endDate) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        String searchValue = (search != null && !search.isBlank()) ? search.trim().toLowerCase() : null;
        Specification<OrderEntity> spec = filterSpec(
                searchValue,
                status != null ? status.getValue() : null,
                financialStatus != null ? financialStatus.getValue() : null,
                fulfillmentStatus != null ? fulfillmentStatus.getValue() : null,
                atStartOfDay(startDate),
                atStartOfNextDay(endDate));
        return orders.findAll(spec, pageable).map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public OrderDetail get(UUID id) {
        return mapper.toDetail(find(id));
    }

    @Transactional(readOnly = true)
    public Page<OrderSummary> listByCustomer(UUID customerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return orders.findByCustomerId(customerId, pageable).map(mapper::toSummary);
    }

    @Transactional
    public OrderDetail fulfill(UUID id, FulfillOrderRequest req) {
        OrderEntity o = find(id);
        FulfillmentEntity f = new FulfillmentEntity();
        f.setStatus("fulfilled");
        f.setTrackingNumber(req.getTrackingNumber());
        f.setTrackingCompany(req.getTrackingCompany());
        f.setTrackingUrl(req.getTrackingUrl());
        f.setShippedAt(OffsetDateTime.now());
        o.addFulfillment(f);
        o.setFulfillmentStatus("fulfilled");
        boolean tracked = req.getTrackingNumber() != null && !req.getTrackingNumber().isBlank();
        String message = tracked
                ? "Order marked as fulfilled — tracking " + req.getTrackingNumber()
                : "Order marked as fulfilled";
        addEntry(o, "fulfillment", message, false);
        orders.saveAndFlush(o);
        notifyCustomer(o, req.getNotifyCustomer(), "Your order has shipped",
                "Good news — your order #" + o.getOrderNumber() + " is on its way."
                        + (tracked ? " Tracking number: " + req.getTrackingNumber() + "." : ""));
        return mapper.toDetail(o);
    }

    @Transactional
    public OrderDetail refund(UUID id, RefundOrderRequest req) {
        OrderEntity o = find(id);
        double amount = req.getAmount() != null ? req.getAmount() : 0;
        o.setFinancialStatus(amount >= o.getTotal() ? "refunded" : "partially_refunded");
        String reason = req.getReason() != null ? req.getReason().getValue() : "other";
        addEntry(o, "refund",
                "Refunded " + amount + " " + o.getCurrency() + " (" + reason + ")", false);
        orders.saveAndFlush(o);
        if (Boolean.TRUE.equals(req.getRestock())) {
            restockOrder(o);
        }
        notifyCustomer(o, req.getNotifyCustomer(), "A refund was issued for your order",
                "We've issued a refund of " + amount + " " + o.getCurrency()
                        + " for your order #" + o.getOrderNumber() + ".");
        return mapper.toDetail(o);
    }

    @Transactional
    public OrderDetail cancel(UUID id, CancelOrderRequest req) {
        OrderEntity o = find(id);
        if ("cancelled".equals(o.getStatus())) {
            throw BusinessException.conflict("ALREADY_CANCELLED", "Order is already cancelled: " + id);
        }
        o.setStatus("cancelled");
        if ("pending".equals(o.getFinancialStatus())) {
            o.setFinancialStatus("cancelled");
        }
        String reason = req.getReason() != null ? req.getReason().getValue() : "other";
        o.setCancelReason(reason);
        o.setCancelledAt(OffsetDateTime.now());
        addEntry(o, "cancellation", "Order cancelled (" + reason + ")", false);
        orders.saveAndFlush(o);
        if (Boolean.TRUE.equals(req.getRestock())) {
            restockOrder(o);
        }
        notifyCustomer(o, req.getNotifyCustomer(), "Your order was cancelled",
                "Your order #" + o.getOrderNumber() + " has been cancelled.");
        return mapper.toDetail(o);
    }

    @Transactional
    public void addNote(UUID id, AddOrderNoteRequest req) {
        OrderEntity o = find(id);
        addEntry(o, "note", req.getMessage(), Boolean.TRUE.equals(req.getIsVisibleToCustomer()));
        orders.save(o);
    }

    /** Resends the order confirmation email to the buyer. */
    @Transactional(readOnly = true)
    public void resendConfirmation(UUID id) {
        OrderEntity o = find(id);
        if (o.getEmail() == null || o.getEmail().isBlank()) {
            throw BusinessException.unprocessable("NO_EMAIL", "Order has no customer email to send to");
        }
        emailService.send(o.getEmail(), "Order #" + o.getOrderNumber() + " confirmation",
                "Here is a copy of your order confirmation. Order total: "
                        + o.getTotal() + " " + o.getCurrency() + ".");
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv(OrderStatus status, LocalDate startDate, LocalDate endDate) {
        Specification<OrderEntity> spec = filterSpec(
                null,
                status != null ? status.getValue() : null,
                null, null,
                atStartOfDay(startDate),
                atStartOfNextDay(endDate));
        CsvWriter csv = new CsvWriter().row("id", "orderNumber", "email", "customerName", "status",
                "financialStatus", "fulfillmentStatus", "currency", "total", "itemCount", "createdAt");
        for (OrderEntity o : orders.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"))) {
            int itemCount = o.getLineItems().stream().mapToInt(OrderLineItemEntity::getQuantity).sum();
            csv.row(o.getId(), o.getOrderNumber(), o.getEmail(), o.getCustomerName(), o.getStatus(),
                    o.getFinancialStatus(), o.getFulfillmentStatus(), o.getCurrency(), o.getTotal(),
                    itemCount, o.getCreatedAt());
        }
        return csv.toBytes();
    }

    // ---- helpers -------------------------------------------------------------

    private Specification<OrderEntity> filterSpec(String searchValue, String statusValue, String financialValue,
                                                  String fulfillmentValue, OffsetDateTime start, OffsetDateTime end) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (statusValue != null) {
                predicates.add(cb.equal(root.get("status"), statusValue));
            }
            if (financialValue != null) {
                predicates.add(cb.equal(root.get("financialStatus"), financialValue));
            }
            if (fulfillmentValue != null) {
                predicates.add(cb.equal(root.get("fulfillmentStatus"), fulfillmentValue));
            }
            if (start != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            }
            if (end != null) {
                predicates.add(cb.lessThan(root.get("createdAt"), end));
            }
            if (searchValue != null) {
                String like = "%" + searchValue + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(root.get("email"), "")), like),
                        cb.like(cb.lower(cb.coalesce(root.get("customerName"), "")), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** Returns each line item's quantity to stock (default location) via the Inventory module. */
    private void restockOrder(OrderEntity o) {
        String note = "Restock from order #" + o.getOrderNumber();
        for (OrderLineItemEntity item : o.getLineItems()) {
            inventoryService.restock(item.getVariantId(), item.getQuantity(), "return", note);
        }
    }

    private void notifyCustomer(OrderEntity o, Boolean notify, String subject, String body) {
        if (Boolean.TRUE.equals(notify) && o.getEmail() != null && !o.getEmail().isBlank()) {
            emailService.send(o.getEmail(), subject, body);
        }
    }

    private void addEntry(OrderEntity o, String type, String message, boolean visibleToCustomer) {
        OrderTimelineEntity entry = new OrderTimelineEntity();
        entry.setType(type);
        entry.setMessage(message);
        entry.setVisibleToCustomer(visibleToCustomer);
        entry.setCreatedBy(actor());
        o.addTimelineEntry(entry);
    }

    private String actor() {
        AuthenticatedMerchant merchant = SecurityUtils.require();
        return merchant.fullName() != null && !merchant.fullName().isBlank()
                ? merchant.fullName()
                : merchant.email();
    }

    private static OffsetDateTime atStartOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay().atOffset(ZoneOffset.UTC) : null;
    }

    private static OffsetDateTime atStartOfNextDay(LocalDate date) {
        return date != null ? date.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC) : null;
    }

    private OrderEntity find(UUID id) {
        return orders.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Order not found: " + id));
    }
}
