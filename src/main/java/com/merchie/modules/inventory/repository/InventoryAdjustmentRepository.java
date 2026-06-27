package com.merchie.modules.inventory.repository;

import com.merchie.modules.inventory.entity.InventoryAdjustmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * The append-only stock-adjustment ledger. History filtering (variant/location) uses
 * {@link JpaSpecificationExecutor}.
 */
public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustmentEntity, UUID>,
        JpaSpecificationExecutor<InventoryAdjustmentEntity> {

    long countByLocationId(UUID locationId);
}
