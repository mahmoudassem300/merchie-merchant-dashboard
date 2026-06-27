package com.merchie.modules.orders.mapper;

import com.merchie.api.model.Address;
import com.merchie.api.model.FinancialStatus;
import com.merchie.api.model.FulfillmentStatus;
import com.merchie.api.model.OrderDetail;
import com.merchie.api.model.OrderDetailAllOfFulfillments;
import com.merchie.api.model.OrderLineItem;
import com.merchie.api.model.OrderStatus;
import com.merchie.api.model.OrderSummary;
import com.merchie.api.model.OrderTimelineEntry;
import com.merchie.modules.orders.entity.FulfillmentEntity;
import com.merchie.modules.orders.entity.OrderAddress;
import com.merchie.modules.orders.entity.OrderEntity;
import com.merchie.modules.orders.entity.OrderLineItemEntity;
import com.merchie.modules.orders.entity.OrderTimelineEntity;
import org.springframework.stereotype.Component;

/**
 * Converts order entities to the generated API models. {@code itemCount} is derived
 * from the loaded line items, so mapping must happen inside the service transaction
 * (the child collections are lazy).
 */
@Component
public class OrderMapper {

    public OrderSummary toSummary(OrderEntity o) {
        return new OrderSummary()
                .id(o.getId())
                .orderNumber(o.getOrderNumber())
                .email(o.getEmail())
                .status(OrderStatus.fromValue(o.getStatus()))
                .financialStatus(FinancialStatus.fromValue(o.getFinancialStatus()))
                .fulfillmentStatus(FulfillmentStatus.fromValue(o.getFulfillmentStatus()))
                .currency(o.getCurrency())
                .total(o.getTotal())
                .itemCount(itemCount(o))
                .customerName(o.getCustomerName())
                .createdAt(o.getCreatedAt());
    }

    public OrderDetail toDetail(OrderEntity o) {
        return new OrderDetail()
                .id(o.getId())
                .orderNumber(o.getOrderNumber())
                .email(o.getEmail())
                .status(OrderStatus.fromValue(o.getStatus()))
                .financialStatus(FinancialStatus.fromValue(o.getFinancialStatus()))
                .fulfillmentStatus(FulfillmentStatus.fromValue(o.getFulfillmentStatus()))
                .currency(o.getCurrency())
                .total(o.getTotal())
                .itemCount(itemCount(o))
                .customerName(o.getCustomerName())
                .createdAt(o.getCreatedAt())
                .phone(o.getPhone())
                .subtotal(o.getSubtotal())
                .discountAmount(o.getDiscountAmount())
                .shippingAmount(o.getShippingAmount())
                .taxAmount(o.getTaxAmount())
                .shippingAddress(toAddress(o.getShippingAddress()))
                .billingAddress(toAddress(o.getBillingAddress()))
                .paymentMethod(o.getPaymentMethod())
                .paymentReference(o.getPaymentReference())
                .discountCode(o.getDiscountCode())
                .notes(o.getNotes())
                .customerNotes(o.getCustomerNotes())
                .lineItems(o.getLineItems().stream().map(this::toLineItem).toList())
                .fulfillments(o.getFulfillments().stream().map(this::toFulfillment).toList())
                .timeline(o.getTimeline().stream().map(this::toTimeline).toList())
                .cancelReason(o.getCancelReason())
                .cancelledAt(o.getCancelledAt())
                .updatedAt(o.getUpdatedAt());
    }

    public OrderLineItem toLineItem(OrderLineItemEntity i) {
        return new OrderLineItem()
                .id(i.getId())
                .productId(i.getProductId())
                .variantId(i.getVariantId())
                .title(i.getTitle())
                .variantTitle(i.getVariantTitle())
                .sku(i.getSku())
                .quantity(i.getQuantity())
                .price(i.getPrice())
                .discountAmount(i.getDiscountAmount())
                .total(i.getTotal())
                .imageUrl(i.getImageUrl());
    }

    public OrderDetailAllOfFulfillments toFulfillment(FulfillmentEntity f) {
        return new OrderDetailAllOfFulfillments()
                .id(f.getId())
                .status(f.getStatus())
                .trackingNumber(f.getTrackingNumber())
                .trackingCompany(f.getTrackingCompany())
                .trackingUrl(f.getTrackingUrl())
                .shippedAt(f.getShippedAt());
    }

    public OrderTimelineEntry toTimeline(OrderTimelineEntity t) {
        return new OrderTimelineEntry()
                .id(t.getId())
                .message(t.getMessage())
                .type(t.getType())
                .isVisibleToCustomer(t.isVisibleToCustomer())
                .createdBy(t.getCreatedBy())
                .createdAt(t.getCreatedAt());
    }

    public Address toAddress(OrderAddress a) {
        if (a == null) {
            return null;
        }
        return new Address()
                .firstName(a.getFirstName())
                .lastName(a.getLastName())
                .address1(a.getAddress1())
                .address2(a.getAddress2())
                .city(a.getCity())
                .country(a.getCountry())
                .countryCode(a.getCountryCode())
                .postalCode(a.getPostalCode())
                .phone(a.getPhone());
    }

    private Integer itemCount(OrderEntity o) {
        return o.getLineItems().stream().mapToInt(OrderLineItemEntity::getQuantity).sum();
    }
}
