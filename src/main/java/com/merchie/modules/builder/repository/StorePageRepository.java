package com.merchie.modules.builder.repository;

import com.merchie.modules.builder.entity.StorePageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Custom store pages in the current tenant's database. */
public interface StorePageRepository extends JpaRepository<StorePageEntity, UUID> {

    boolean existsBySlug(String slug);
}
