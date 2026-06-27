package com.merchie.modules.inventory.repository;

import com.merchie.modules.inventory.entity.InventoryLocationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Stock locations in the current tenant's database. */
public interface InventoryLocationRepository extends JpaRepository<InventoryLocationEntity, UUID> {

    Optional<InventoryLocationEntity> findFirstByIsDefaultTrue();

    Optional<InventoryLocationEntity> findFirstByOrderByCreatedAtAsc();

    List<InventoryLocationEntity> findAllByOrderByCreatedAtAsc();
}
