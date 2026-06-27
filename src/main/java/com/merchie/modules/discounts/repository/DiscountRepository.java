package com.merchie.modules.discounts.repository;

import com.merchie.modules.discounts.entity.DiscountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Discounts in the current tenant's database. The optional {@code isActive} list
 * filter is applied via {@link JpaSpecificationExecutor}; {@code existsByCode}
 * guards code uniqueness on create/update and during bulk generation.
 */
public interface DiscountRepository extends JpaRepository<DiscountEntity, UUID>,
        JpaSpecificationExecutor<DiscountEntity> {

    boolean existsByCode(String code);
}
