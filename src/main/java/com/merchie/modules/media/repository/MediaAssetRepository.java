package com.merchie.modules.media.repository;

import com.merchie.modules.media.entity.MediaAssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

/**
 * Media assets in the current tenant's database. List filtering (search over
 * filename/alt, folder, mimeType) uses {@link JpaSpecificationExecutor}.
 */
public interface MediaAssetRepository extends JpaRepository<MediaAssetEntity, UUID>,
        JpaSpecificationExecutor<MediaAssetEntity> {
}
