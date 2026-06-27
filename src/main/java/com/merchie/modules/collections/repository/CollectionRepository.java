package com.merchie.modules.collections.repository;

import com.merchie.modules.collections.entity.CollectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Collections in the current tenant's database. List filtering uses
 * {@link JpaSpecificationExecutor} so the optional {@code type} filter is only
 * applied when present.
 */
public interface CollectionRepository extends JpaRepository<CollectionEntity, UUID>,
        JpaSpecificationExecutor<CollectionEntity> {

    boolean existsBySlug(String slug);
}
