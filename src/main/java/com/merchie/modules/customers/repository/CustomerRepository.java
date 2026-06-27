package com.merchie.modules.customers.repository;

import com.merchie.modules.customers.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Customers in the current tenant's database. List filtering uses
 * {@link JpaSpecificationExecutor} so optional filters (search/minSpent/maxSpent)
 * are only added as predicates when present.
 */
public interface CustomerRepository extends JpaRepository<CustomerEntity, UUID>,
        JpaSpecificationExecutor<CustomerEntity> {
}
