package com.merchie.modules.builder.repository;

import com.merchie.modules.builder.entity.ThemeSettingsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** The single theme-settings row in the current tenant's database. */
public interface ThemeSettingsRepository extends JpaRepository<ThemeSettingsEntity, UUID> {

    Optional<ThemeSettingsEntity> findFirstByOrderByCreatedAtAsc();
}
