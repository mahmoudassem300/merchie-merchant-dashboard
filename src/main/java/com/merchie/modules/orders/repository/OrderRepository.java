package com.merchie.modules.orders.repository;

import com.merchie.modules.orders.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Orders in the current tenant's database. List filtering (status/financial/
 * fulfillment/date/search) uses {@link JpaSpecificationExecutor}; the customer
 * sub-resource uses the derived {@link #findByCustomerId} query.
 */
public interface OrderRepository extends JpaRepository<OrderEntity, UUID>,
        JpaSpecificationExecutor<OrderEntity> {

    Page<OrderEntity> findByCustomerId(UUID customerId, Pageable pageable);
}
