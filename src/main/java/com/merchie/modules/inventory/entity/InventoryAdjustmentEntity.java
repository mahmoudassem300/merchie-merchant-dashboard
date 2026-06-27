package com.merchie.modules.inventory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * An append-only stock-change ledger row (table {@code inventory_adjustments}).
 * {@code variantId} is a soft reference (no FK) so the audit trail survives a
 * hard-deleted variant; {@code delta} is signed and {@code resultingAvailable} is the
 * level's available stock immediately after the change.
 */
@Entity
@Table(name = "inventory_adjustments")
public class InventoryAdjustmentEntity {

    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "location_id")
    private InventoryLocationEntity location;

    @Column(nullable = false)
    private UUID variantId;

    @Column(nullable = false)
    private int delta;

    @Column(nullable = false)
    private String mode;

    @Column(nullable = false)
    private String reason;

    @Column(length = 500)
    private String note;

    @Column(nullable = false)
    private int resultingAvailable;

    private String createdBy;

    @CreationTimestamp
    @Column(updatable = false)
    private OffsetDateTime createdAt;

    public UUID getId() {
        return id;
    }

    public InventoryLocationEntity getLocation() {
        return location;
    }

    public void setLocation(InventoryLocationEntity location) {
        this.location = location;
    }

    public UUID getVariantId() {
        return variantId;
    }

    public void setVariantId(UUID variantId) {
        this.variantId = variantId;
    }

    public int getDelta() {
        return delta;
    }

    public void setDelta(int delta) {
        this.delta = delta;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getResultingAvailable() {
        return resultingAvailable;
    }

    public void setResultingAvailable(int resultingAvailable) {
        this.resultingAvailable = resultingAvailable;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
