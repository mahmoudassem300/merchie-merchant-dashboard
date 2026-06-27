package com.merchie.modules.products.repository;

import com.merchie.modules.products.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Products in the current tenant's database. List filtering uses
 * {@link JpaSpecificationExecutor} so optional filters (status/search) are only
 * added as predicates when present — avoiding null-bind type errors and scaling
 * cleanly to the richer filters of later modules.
 */
public interface ProductRepository extends JpaRepository<ProductEntity, UUID>,
        JpaSpecificationExecutor<ProductEntity> {

    boolean existsBySlug(String slug);
}
