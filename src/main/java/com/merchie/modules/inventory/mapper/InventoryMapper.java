package com.merchie.modules.inventory.mapper;

import com.merchie.api.model.InventoryAdjustment;
import com.merchie.api.model.InventoryLevel;
import com.merchie.api.model.InventoryLocation;
import com.merchie.modules.inventory.entity.InventoryAdjustmentEntity;
import com.merchie.modules.inventory.entity.InventoryLevelEntity;
import com.merchie.modules.inventory.entity.InventoryLocationEntity;
import com.merchie.modules.products.entity.ProductVariantEntity;
import org.springframework.stereotype.Component;

/**
 * Converts inventory entities to the generated API models. Level mapping navigates
 * the variant + product associations, so it must run inside the service transaction
 * (the associations are lazy). Adjustment mapping takes the resolved variant
 * (possibly {@code null} for a since-deleted variant) for title/SKU display.
 */
@Component
public class InventoryMapper {

    public InventoryLocation toLocation(InventoryLocationEntity e) {
        return new InventoryLocation()
                .id(e.getId())
                .name(e.getName())
                .code(e.getCode())
                .address(e.getAddress())
                .isDefault(e.isDefault())
                .isActive(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt());
    }

    public InventoryLevel toLevel(InventoryLevelEntity l) {
        ProductVariantEntity v = l.getVariant();
        Integer threshold = v.getLowStockThreshold();
        boolean low = threshold != null && l.getAvailable() <= threshold;
        return new InventoryLevel()
                .locationId(l.getLocation().getId())
                .locationName(l.getLocation().getName())
                .variantId(v.getId())
                .productId(v.getProduct().getId())
                .productTitle(v.getProduct().getTitle())
                .variantTitle(v.getTitle())
                .sku(v.getSku())
                .available(l.getAvailable())
                .reserved(l.getReserved())
                .onHand(l.getAvailable() + l.getReserved())
                .lowStockThreshold(threshold)
                .low(low)
                .updatedAt(l.getUpdatedAt());
    }

    public InventoryAdjustment toAdjustment(InventoryAdjustmentEntity a, ProductVariantEntity variant) {
        return new InventoryAdjustment()
                .id(a.getId())
                .locationId(a.getLocation().getId())
                .locationName(a.getLocation().getName())
                .variantId(a.getVariantId())
                .productTitle(variant != null && variant.getProduct() != null ? variant.getProduct().getTitle() : null)
                .sku(variant != null ? variant.getSku() : null)
                .delta(a.getDelta())
                .mode(a.getMode())
                .reason(a.getReason())
                .note(a.getNote())
                .resultingAvailable(a.getResultingAvailable())
                .createdBy(a.getCreatedBy())
                .createdAt(a.getCreatedAt());
    }
}
