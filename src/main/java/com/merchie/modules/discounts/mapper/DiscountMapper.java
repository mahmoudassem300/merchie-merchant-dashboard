package com.merchie.modules.discounts.mapper;

import com.merchie.api.model.CreateDiscountRequest;
import com.merchie.api.model.Discount;
import com.merchie.api.model.DiscountType;
import com.merchie.api.model.UpdateDiscountRequest;
import com.merchie.modules.discounts.entity.DiscountEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * Converts discount entities to the generated API model and applies request DTOs
 * onto entities. {@code applyRequest} is patch-style (only non-null fields are
 * written) so it serves both create (required fields always present) and update.
 */
@Component
public class DiscountMapper {

    public Discount toDiscount(DiscountEntity d) {
        return new Discount()
                .id(d.getId())
                .code(d.getCode())
                .type(DiscountType.fromValue(d.getType()))
                .value(d.getValue())
                .appliesTo(d.getAppliesTo())
                .targetIds(d.getTargetIds())
                .minOrderAmount(d.getMinOrderAmount())
                .usageLimit(d.getUsageLimit())
                .usedCount(d.getUsedCount())
                .oncePerCustomer(d.isOncePerCustomer())
                .isActive(d.isActive())
                .startsAt(d.getStartsAt())
                .endsAt(d.getEndsAt())
                .createdAt(d.getCreatedAt());
    }

    public void applyRequest(DiscountEntity d, CreateDiscountRequest req) {
        if (req.getCode() != null) {
            d.setCode(req.getCode().trim());
        }
        if (req.getType() != null) {
            d.setType(req.getType().getValue());
        }
        if (req.getValue() != null) {
            d.setValue(req.getValue());
        }
        if (req.getAppliesTo() != null) {
            d.setAppliesTo(req.getAppliesTo().getValue());
        }
        // Only replace when a non-empty list is sent. The generator initializes array
        // fields to an empty list (not null) even with no schema default, so a guard of
        // "!= null" alone would wipe targetIds on any partial update that omits it.
        // (To disable targeting, set appliesTo=all rather than clearing targetIds.)
        if (req.getTargetIds() != null && !req.getTargetIds().isEmpty()) {
            d.setTargetIds(new ArrayList<>(req.getTargetIds()));
        }
        if (req.getMinOrderAmount() != null) {
            d.setMinOrderAmount(req.getMinOrderAmount());
        }
        if (req.getMinQuantity() != null) {
            d.setMinQuantity(req.getMinQuantity());
        }
        if (req.getUsageLimit() != null) {
            d.setUsageLimit(req.getUsageLimit());
        }
        if (req.getOncePerCustomer() != null) {
            d.setOncePerCustomer(req.getOncePerCustomer());
        }
        if (req.getStartsAt() != null) {
            d.setStartsAt(req.getStartsAt());
        }
        if (req.getEndsAt() != null) {
            d.setEndsAt(req.getEndsAt());
        }
    }

    /**
     * Patch-style apply for updates. Uses {@link UpdateDiscountRequest} (no required
     * fields, no defaults) so omitted fields are genuinely null and left unchanged —
     * unlike {@link CreateDiscountRequest}, whose generated defaults would overwrite.
     */
    public void applyUpdate(DiscountEntity d, UpdateDiscountRequest req) {
        if (req.getCode() != null) {
            d.setCode(req.getCode().trim());
        }
        if (req.getType() != null) {
            d.setType(req.getType().getValue());
        }
        if (req.getValue() != null) {
            d.setValue(req.getValue());
        }
        if (req.getAppliesTo() != null) {
            d.setAppliesTo(req.getAppliesTo().getValue());
        }
        // Only replace when a non-empty list is sent. The generator initializes array
        // fields to an empty list (not null) even with no schema default, so a guard of
        // "!= null" alone would wipe targetIds on any partial update that omits it.
        // (To disable targeting, set appliesTo=all rather than clearing targetIds.)
        if (req.getTargetIds() != null && !req.getTargetIds().isEmpty()) {
            d.setTargetIds(new ArrayList<>(req.getTargetIds()));
        }
        if (req.getMinOrderAmount() != null) {
            d.setMinOrderAmount(req.getMinOrderAmount());
        }
        if (req.getMinQuantity() != null) {
            d.setMinQuantity(req.getMinQuantity());
        }
        if (req.getUsageLimit() != null) {
            d.setUsageLimit(req.getUsageLimit());
        }
        if (req.getOncePerCustomer() != null) {
            d.setOncePerCustomer(req.getOncePerCustomer());
        }
        if (req.getStartsAt() != null) {
            d.setStartsAt(req.getStartsAt());
        }
        if (req.getEndsAt() != null) {
            d.setEndsAt(req.getEndsAt());
        }
    }
}
