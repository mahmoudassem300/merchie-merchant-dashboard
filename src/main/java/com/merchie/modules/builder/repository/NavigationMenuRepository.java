package com.merchie.modules.builder.repository;

import com.merchie.modules.builder.entity.NavigationMenuEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Navigation menus in the current tenant's database, addressed by handle. */
public interface NavigationMenuRepository extends JpaRepository<NavigationMenuEntity, UUID> {

    Optional<NavigationMenuEntity> findByHandle(String handle);
}
