package com.merchie.modules.customers.web;

import com.merchie.api.MerchantCustomersApiDelegate;
import com.merchie.api.model.CustomerDetailResponse;
import com.merchie.api.model.CustomerListResponse;
import com.merchie.api.model.CustomerListResponseData;
import com.merchie.api.model.CustomerSummary;
import com.merchie.api.model.OrderListResponse;
import com.merchie.api.model.OrderListResponseData;
import com.merchie.api.model.OrderSummary;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.UpdateCustomerRequest;
import com.merchie.csv.CsvSupport;
import com.merchie.modules.customers.service.CustomerService;
import com.merchie.modules.orders.service.OrderService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Implements the generated {@link MerchantCustomersApiDelegate} for the MVP customer
 * endpoints, mapping HTTP DTOs to/from {@link CustomerService}. CSV export keeps the
 * generated {@code 501 Not Implemented} default until the CSV infra service lands.
 * {@code GET /{id}/orders} is served from the Orders module.
 */
@Service
public class MerchantCustomersApiDelegateImpl implements MerchantCustomersApiDelegate {

    private final CustomerService customerService;
    private final OrderService orderService;

    public MerchantCustomersApiDelegateImpl(CustomerService customerService, OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @Override
    public ResponseEntity<CustomerListResponse> listCustomers(Integer page, Integer size, String search,
                                                              String sortBy, String sortDir,
                                                              Double minSpent, Double maxSpent) {
        Page<CustomerSummary> result = customerService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                search, sortBy, sortDir, minSpent, maxSpent);
        CustomerListResponseData data = new CustomerListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new CustomerListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<CustomerDetailResponse> getCustomerById(UUID id) {
        return ResponseEntity.ok(new CustomerDetailResponse().success(true).data(customerService.get(id)));
    }

    @Override
    public ResponseEntity<CustomerDetailResponse> updateCustomer(UUID id, UpdateCustomerRequest req) {
        return ResponseEntity.ok(new CustomerDetailResponse().success(true).data(customerService.update(id, req)));
    }

    @Override
    public ResponseEntity<OrderListResponse> getCustomerOrders(UUID id, Integer page, Integer size) {
        customerService.requireExists(id);
        Page<OrderSummary> result = orderService.listByCustomer(id,
                page != null ? page : 0,
                size != null ? size : 20);
        OrderListResponseData data = new OrderListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new OrderListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<Resource> exportCustomers() {
        return CsvSupport.download(customerService.exportCsv(), "customers.csv");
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
