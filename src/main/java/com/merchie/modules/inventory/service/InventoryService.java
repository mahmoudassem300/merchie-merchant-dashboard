package com.merchie.modules.inventory.service;

import com.merchie.api.model.AdjustInventoryRequest;
import com.merchie.api.model.AdjustInventoryResult;
import com.merchie.api.model.CreateLocationRequest;
import com.merchie.api.model.InventoryAdjustment;
import com.merchie.api.model.InventoryLevel;
import com.merchie.api.model.InventoryLocation;
import com.merchie.api.model.UpdateLocationRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.modules.inventory.entity.InventoryAdjustmentEntity;
import com.merchie.modules.inventory.entity.InventoryLevelEntity;
import com.merchie.modules.inventory.entity.InventoryLocationEntity;
import com.merchie.modules.inventory.mapper.InventoryMapper;
import com.merchie.modules.inventory.repository.InventoryAdjustmentRepository;
import com.merchie.modules.inventory.repository.InventoryLevelRepository;
import com.merchie.modules.inventory.repository.InventoryLocationRepository;
import com.merchie.modules.products.entity.ProductVariantEntity;
import com.merchie.modules.products.repository.ProductVariantRepository;
import com.merchie.security.AuthenticatedMerchant;
import com.merchie.security.SecurityUtils;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Stock management against the current tenant's database. Owns locations, per-variant
 * levels, and the adjustment ledger. Every stock change goes through
 * {@link #applyAbsolute} which writes a ledger row and keeps
 * {@link ProductVariantEntity#getInventoryQuantity()} in sync (the denormalized total
 * read by Products list/detail and Analytics out-of-stock). {@link #restock} is the
 * hook Orders calls on refund/cancel.
 */
@Service
public class InventoryService {

    private final InventoryLocationRepository locations;
    private final InventoryLevelRepository levels;
    private final InventoryAdjustmentRepository adjustments;
    private final ProductVariantRepository variants;
    private final InventoryMapper mapper;

    public InventoryService(InventoryLocationRepository locations, InventoryLevelRepository levels,
                            InventoryAdjustmentRepository adjustments, ProductVariantRepository variants,
                            InventoryMapper mapper) {
        this.locations = locations;
        this.levels = levels;
        this.adjustments = adjustments;
        this.variants = variants;
        this.mapper = mapper;
    }

    // ---- locations -----------------------------------------------------------

    @Transactional(readOnly = true)
    public List<InventoryLocation> listLocations() {
        return locations.findAllByOrderByCreatedAtAsc().stream().map(mapper::toLocation).toList();
    }

    @Transactional(readOnly = true)
    public InventoryLocation getLocation(UUID id) {
        return mapper.toLocation(findLocation(id));
    }

    @Transactional
    public InventoryLocation createLocation(CreateLocationRequest req) {
        InventoryLocationEntity e = new InventoryLocationEntity();
        e.setName(req.getName());
        e.setCode(req.getCode());
        e.setAddress(req.getAddress());
        if (Boolean.TRUE.equals(req.getIsDefault()) || locations.count() == 0) {
            clearDefault();
            e.setDefault(true);
        }
        return mapper.toLocation(locations.save(e));
    }

    @Transactional
    public InventoryLocation updateLocation(UUID id, UpdateLocationRequest req) {
        InventoryLocationEntity e = findLocation(id);
        if (req.getName() != null) {
            e.setName(req.getName());
        }
        if (req.getCode() != null) {
            e.setCode(req.getCode());
        }
        if (req.getAddress() != null) {
            e.setAddress(req.getAddress());
        }
        if (req.getIsActive() != null) {
            e.setActive(req.getIsActive());
        }
        if (Boolean.TRUE.equals(req.getIsDefault())) {
            clearDefault();
            e.setDefault(true);
        }
        return mapper.toLocation(locations.save(e));
    }

    @Transactional
    public void deleteLocation(UUID id) {
        InventoryLocationEntity e = findLocation(id);
        if (e.isDefault()) {
            throw BusinessException.conflict("DEFAULT_LOCATION", "Cannot delete the default location");
        }
        if (levels.onHandByLocation(id) > 0) {
            throw BusinessException.conflict("LOCATION_HAS_STOCK",
                    "Cannot delete a location that still holds stock");
        }
        if (adjustments.countByLocationId(id) > 0) {
            throw BusinessException.conflict("LOCATION_HAS_HISTORY",
                    "Cannot delete a location with adjustment history — deactivate it instead");
        }
        locations.delete(e); // its zero-stock levels cascade via the FK
    }

    // ---- levels --------------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<InventoryLevel> listLevels(int page, int size, UUID locationId, Boolean lowStock, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        return levels.findAll(levelSpec(locationId, lowStock, search), pageable).map(mapper::toLevel);
    }

    // ---- adjustments ---------------------------------------------------------

    @Transactional
    public AdjustInventoryResult adjust(AdjustInventoryRequest req) {
        ProductVariantEntity variant = findVariant(req.getVariantId());
        InventoryLocationEntity location = resolveLocation(req.getLocationId());
        InventoryLevelEntity level = getOrCreateLevel(location, variant);

        int qty = req.getQuantity() != null ? req.getQuantity() : 0;
        String mode = req.getMode().getValue();
        int current = level.getAvailable();
        int newAvailable = switch (mode) {
            case "set" -> qty;
            case "add" -> current + qty;
            case "remove" -> Math.max(0, current - qty);
            default -> current;
        };
        String reason = req.getReason() != null ? req.getReason().getValue() : "correction";
        InventoryAdjustmentEntity adj = applyAbsolute(level, newAvailable, mode, reason, req.getNote());
        return new AdjustInventoryResult()
                .level(mapper.toLevel(level))
                .adjustment(mapper.toAdjustment(adj, variant));
    }

    @Transactional(readOnly = true)
    public Page<InventoryAdjustment> listAdjustments(int page, int size, UUID variantId, UUID locationId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<InventoryAdjustmentEntity> result = adjustments.findAll(adjSpec(variantId, locationId), pageable);
        Set<UUID> ids = result.getContent().stream()
                .map(InventoryAdjustmentEntity::getVariantId).collect(Collectors.toSet());
        Map<UUID, ProductVariantEntity> byId = variants.findAllById(ids).stream()
                .collect(Collectors.toMap(ProductVariantEntity::getId, v -> v));
        return result.map(a -> mapper.toAdjustment(a, byId.get(a.getVariantId())));
    }

    /**
     * Adds stock back for a variant at the default location and records the ledger row.
     * Called by Orders on refund/cancel restock. No-ops for an unknown/deleted variant
     * or a non-positive quantity, so callers can fire it blindly per line item.
     */
    @Transactional
    public void restock(UUID variantId, int quantity, String reason, String note) {
        if (variantId == null || quantity <= 0) {
            return;
        }
        ProductVariantEntity variant = variants.findById(variantId).orElse(null);
        if (variant == null) {
            return;
        }
        InventoryLevelEntity level = getOrCreateLevel(getOrCreateDefaultLocation(), variant);
        applyAbsolute(level, level.getAvailable() + quantity, "add",
                reason != null ? reason : "return", note);
    }

    // ---- helpers -------------------------------------------------------------

    /** Single choke point for every stock mutation: update level, write ledger, sync variant total. */
    private InventoryAdjustmentEntity applyAbsolute(InventoryLevelEntity level, int newAvailable,
                                                    String mode, String reason, String note) {
        int delta = newAvailable - level.getAvailable();
        level.setAvailable(newAvailable);
        levels.save(level);

        InventoryAdjustmentEntity adj = new InventoryAdjustmentEntity();
        adj.setLocation(level.getLocation());
        adj.setVariantId(level.getVariant().getId());
        adj.setDelta(delta);
        adj.setMode(mode);
        adj.setReason(reason);
        adj.setNote(note);
        adj.setResultingAvailable(newAvailable);
        adj.setCreatedBy(actor());
        adjustments.save(adj);

        ProductVariantEntity v = level.getVariant();
        v.setInventoryQuantity((int) levels.sumAvailableByVariantId(v.getId()));
        variants.save(v);
        return adj;
    }

    private InventoryLevelEntity getOrCreateLevel(InventoryLocationEntity location, ProductVariantEntity variant) {
        return levels.findByLocationIdAndVariantId(location.getId(), variant.getId())
                .orElseGet(() -> {
                    InventoryLevelEntity l = new InventoryLevelEntity();
                    l.setLocation(location);
                    l.setVariant(variant);
                    return l; // persisted by applyAbsolute
                });
    }

    private InventoryLocationEntity resolveLocation(UUID locationId) {
        return locationId != null ? findLocation(locationId) : getOrCreateDefaultLocation();
    }

    private InventoryLocationEntity getOrCreateDefaultLocation() {
        return locations.findFirstByIsDefaultTrue()
                .or(locations::findFirstByOrderByCreatedAtAsc)
                .orElseGet(() -> {
                    InventoryLocationEntity e = new InventoryLocationEntity();
                    e.setName("Default");
                    e.setCode("DEFAULT");
                    e.setDefault(true);
                    e.setActive(true);
                    return locations.save(e);
                });
    }

    private void clearDefault() {
        locations.findFirstByIsDefaultTrue().ifPresent(d -> {
            d.setDefault(false);
            locations.save(d);
        });
    }

    private Specification<InventoryLevelEntity> levelSpec(UUID locationId, Boolean lowStock, String search) {
        return (root, query, cb) -> {
            Join<Object, Object> variant = root.join("variant");
            Join<Object, Object> product = variant.join("product");
            List<Predicate> ps = new ArrayList<>();
            if (locationId != null) {
                ps.add(cb.equal(root.get("location").get("id"), locationId));
            }
            if (Boolean.TRUE.equals(lowStock)) {
                ps.add(cb.isNotNull(variant.get("lowStockThreshold")));
                ps.add(cb.lessThanOrEqualTo(root.<Integer>get("available"),
                        variant.<Integer>get("lowStockThreshold")));
            }
            if (search != null && !search.isBlank()) {
                String like = "%" + search.trim().toLowerCase() + "%";
                ps.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(product.<String>get("title"), "")), like),
                        cb.like(cb.lower(cb.coalesce(variant.<String>get("title"), "")), like),
                        cb.like(cb.lower(cb.coalesce(variant.<String>get("sku"), "")), like)));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private Specification<InventoryAdjustmentEntity> adjSpec(UUID variantId, UUID locationId) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (variantId != null) {
                ps.add(cb.equal(root.get("variantId"), variantId));
            }
            if (locationId != null) {
                ps.add(cb.equal(root.get("location").get("id"), locationId));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private String actor() {
        AuthenticatedMerchant m = SecurityUtils.require();
        return m.fullName() != null && !m.fullName().isBlank() ? m.fullName() : m.email();
    }

    private InventoryLocationEntity findLocation(UUID id) {
        return locations.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Location not found: " + id));
    }

    private ProductVariantEntity findVariant(UUID id) {
        return variants.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Variant not found: " + id));
    }
}
