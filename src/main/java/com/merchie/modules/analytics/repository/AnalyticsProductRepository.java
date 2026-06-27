package com.merchie.modules.analytics.repository;

import com.merchie.modules.products.entity.ProductEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Read-only catalog counts for the dashboard overview. Narrow {@link Repository}
 * (Analytics never writes and owns no tables).
 */
public interface AnalyticsProductRepository extends Repository<ProductEntity, UUID> {

    /** Number of products in the {@code active} status. */
    @Query("select count(p) from ProductEntity p where p.status = 'active'")
    long countActiveProducts();

    /**
     * Active products with no in-stock variant — i.e. they have at least one variant
     * and every variant tracks inventory and is at/below zero. Products with an
     * untracked variant (or none at all) are not counted as out of stock.
     */
    @Query("""
            select count(p) from ProductEntity p
            where p.status = 'active'
              and exists (select 1 from ProductVariantEntity v where v.product = p)
              and not exists (
                select 1 from ProductVariantEntity v2
                where v2.product = p and (v2.trackInventory = false or v2.inventoryQuantity > 0))
            """)
    long countOutOfStockProducts();

    /** Image URLs for a product, ordered by position; take the first as the primary. */
    @Query("select i.url from ProductImageEntity i where i.product.id = :productId order by i.position asc")
    List<String> findImageUrls(@Param("productId") UUID productId, Pageable pageable);
}
