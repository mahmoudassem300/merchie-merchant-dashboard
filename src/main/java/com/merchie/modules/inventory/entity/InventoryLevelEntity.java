package com.merchie.modules.inventory.entity;

import com.merchie.modules.products.entity.ProductVariantEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Stock held for one {@link ProductVariantEntity} at one
 * {@link InventoryLocationEntity} (table {@code inventory_levels}, unique per
 * location+variant). {@code available} is sellable stock; {@code reserved} is
 * committed-but-not-shipped (kept at 0 until storefront checkout reservation lands).
 * Deleting the variant cascades the level (FK), so this carries a real association.
 */
@Entity
@Table(name = "inventory_levels",
        uniqueConstraints = @UniqueConstraint(columnNames = {"location_id", "variant_id"}))
public class InventoryLevelEntity {

    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id")
    private InventoryLocationEntity location;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id")
    private ProductVariantEntity variant;

    @Column(nullable = false)
    private int available = 0;

    @Column(nullable = false)
    private int reserved = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    private OffsetDateTime updatedAt;

    public UUID getId() {
        return id;
    }

    public InventoryLocationEntity getLocation() {
        return location;
    }

    public void setLocation(InventoryLocationEntity location) {
        this.location = location;
    }

    public ProductVariantEntity getVariant() {
        return variant;
    }

    public void setVariant(ProductVariantEntity variant) {
        this.variant = variant;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public int getReserved() {
        return reserved;
    }

    public void setReserved(int reserved) {
        this.reserved = reserved;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
