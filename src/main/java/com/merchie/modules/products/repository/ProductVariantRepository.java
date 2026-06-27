package com.merchie.modules.products.repository;

import com.merchie.modules.products.entity.ProductVariantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductVariantRepository extends JpaRepository<ProductVariantEntity, UUID> {

    Optional<ProductVariantEntity> findByIdAndProductId(UUID id, UUID productId);
}
