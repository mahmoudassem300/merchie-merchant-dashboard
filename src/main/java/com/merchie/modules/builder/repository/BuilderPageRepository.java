package com.merchie.modules.builder.repository;

import com.merchie.modules.builder.entity.BuilderPageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/** Builder pages in the current tenant's database, addressed by slug. */
public interface BuilderPageRepository extends JpaRepository<BuilderPageEntity, UUID> {

    Optional<BuilderPageEntity> findBySlug(String slug);
}
