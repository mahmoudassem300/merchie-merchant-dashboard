package com.merchie.modules.settings.repository;

import com.merchie.modules.settings.entity.StoreSettingsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * The single {@link StoreSettingsEntity} row in the current tenant's database.
 * {@link #findFirstByOrderByCreatedAtAsc()} fetches it (the service creates it on
 * first access).
 */
public interface StoreSettingsRepository extends JpaRepository<StoreSettingsEntity, UUID> {

    Optional<StoreSettingsEntity> findFirstByOrderByCreatedAtAsc();
}
