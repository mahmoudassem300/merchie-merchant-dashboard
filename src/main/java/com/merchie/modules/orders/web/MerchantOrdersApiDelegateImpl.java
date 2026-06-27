package com.merchie.modules.orders.web;

import com.merchie.api.MerchantOrdersApiDelegate;
import com.merchie.api.model.AddOrderNoteRequest;
import com.merchie.api.model.CancelOrderRequest;
import com.merchie.api.model.FinancialStatus;
import com.merchie.api.model.FulfillOrderRequest;
import com.merchie.api.model.FulfillmentStatus;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.OrderDetailResponse;
import com.merchie.api.model.OrderListResponse;
import com.merchie.api.model.OrderListResponseData;
import com.merchie.api.model.OrderStatus;
import com.merchie.api.model.OrderSummary;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.RefundOrderRequest;
import com.merchie.csv.CsvSupport;
import com.merchie.modules.orders.service.OrderService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantOrdersApiDelegate}, mapping HTTP DTOs
 * to/from {@link OrderService}. Resend-confirmation (Email) and CSV export keep the
 * generated {@code 501 Not Implemented} default until their infra services land.
 */
@Service
public class MerchantOrdersApiDelegateImpl implements MerchantOrdersApiDelegate {

    private final OrderService orderService;

    public MerchantOrdersApiDelegateImpl(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public ResponseEntity<OrderListResponse> listOrders(Integer page, Integer size, String search,
                                                        OrderStatus status, FinancialStatus financialStatus,
                                                        FulfillmentStatus fulfillmentStatus,
                                                        LocalDate startDate, LocalDate endDate) {
        Page<OrderSummary> result = orderService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                search, status, financialStatus, fulfillmentStatus, startDate, endDate);
        OrderListResponseData data = new OrderListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new OrderListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> getOrderById(UUID id) {
        return ResponseEntity.ok(new OrderDetailResponse().success(true).data(orderService.get(id)));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> fulfillOrder(UUID id, FulfillOrderRequest req) {
        return ResponseEntity.ok(new OrderDetailResponse().success(true).data(orderService.fulfill(id, req)));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> refundOrder(UUID id, RefundOrderRequest req) {
        return ResponseEntity.ok(new OrderDetailResponse().success(true).data(orderService.refund(id, req)));
    }

    @Override
    public ResponseEntity<OrderDetailResponse> cancelOrder(UUID id, CancelOrderRequest req) {
        return ResponseEntity.ok(new OrderDetailResponse().success(true).data(orderService.cancel(id, req)));
    }

    @Override
    public ResponseEntity<ModelApiResponse> addOrderNote(UUID id, AddOrderNoteRequest req) {
        orderService.addNote(id, req);
        return ResponseEntity.ok(new ModelApiResponse()
                .success(true).message("Note added").timestamp(OffsetDateTime.now()));
    }

    @Override
    public ResponseEntity<ModelApiResponse> resendOrderConfirmation(UUID id) {
        orderService.resendConfirmation(id);
        return ResponseEntity.ok(new ModelApiResponse()
                .success(true).message("Confirmation email sent").timestamp(OffsetDateTime.now()));
    }

    @Override
    public ResponseEntity<Resource> exportOrders(OrderStatus status, LocalDate startDate, LocalDate endDate) {
        return CsvSupport.download(orderService.exportCsv(status, startDate, endDate), "orders.csv");
    }

    private PageMeta toPageMeta(Page<?> page) {
        return new PageMeta()
                .totalItems(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious());
    }
}
