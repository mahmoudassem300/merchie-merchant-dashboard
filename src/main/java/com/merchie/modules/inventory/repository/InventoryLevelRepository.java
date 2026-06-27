package com.merchie.modules.inventory.repository;

import com.merchie.modules.inventory.entity.InventoryLevelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/**
 * Per-variant stock levels. List filtering (location/lowStock/search, the last two
 * joining the variant + product) uses {@link JpaSpecificationExecutor}.
 */
public interface InventoryLevelRepository extends JpaRepository<InventoryLevelEntity, UUID>,
        JpaSpecificationExecutor<InventoryLevelEntity> {

    Optional<InventoryLevelEntity> findByLocationIdAndVariantId(UUID locationId, UUID variantId);

    long countByLocationId(UUID locationId);

    /** Total sellable stock for a variant across all locations — the variant's denormalized total. */
    @Query("select coalesce(sum(l.available), 0) from InventoryLevelEntity l where l.variant.id = :variantId")
    long sumAvailableByVariantId(@Param("variantId") UUID variantId);

    /** Physical stock (available + reserved) held at a location — guards location deletion. */
    @Query("select coalesce(sum(l.available + l.reserved), 0) from InventoryLevelEntity l where l.location.id = :locationId")
    long onHandByLocation(@Param("locationId") UUID locationId);
}
