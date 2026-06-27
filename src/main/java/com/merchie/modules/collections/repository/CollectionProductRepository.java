package com.merchie.modules.collections.repository;

import com.merchie.modules.collections.entity.CollectionProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Collection membership rows. Exposes the product ids in a collection (ordered)
 * so the Products list endpoint can offer a {@code collectionId} filter without
 * loading the whole collection aggregate.
 */
public interface CollectionProductRepository extends JpaRepository<CollectionProductEntity, UUID> {

    @Query("select cp.productId from CollectionProductEntity cp "
            + "where cp.collection.id = :collectionId order by cp.position asc")
    List<UUID> findProductIdsByCollectionId(@Param("collectionId") UUID collectionId);
}
