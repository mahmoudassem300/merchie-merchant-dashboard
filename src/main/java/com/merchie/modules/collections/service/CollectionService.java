package com.merchie.modules.collections.service;

import com.merchie.api.model.CollectionDetail;
import com.merchie.api.model.CollectionSummary;
import com.merchie.api.model.CreateCollectionRequest;
import com.merchie.api.model.ProductSummary;
import com.merchie.api.model.UpdateCollectionRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.modules.collections.entity.CollectionEntity;
import com.merchie.modules.collections.entity.CollectionProductEntity;
import com.merchie.modules.collections.mapper.CollectionMapper;
import com.merchie.modules.collections.repository.CollectionRepository;
import com.merchie.modules.products.entity.ProductEntity;
import com.merchie.modules.products.mapper.ProductMapper;
import com.merchie.modules.products.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Collection business logic against the current tenant's database. Membership is
 * explicit (the {@code collection_products} rows); the detail view resolves those
 * ids into live {@link ProductSummary}s via the Products module's repository and
 * mapper. Mapping happens inside these transactions so lazy collections load safely.
 */
@Service
public class CollectionService {

    private final CollectionRepository collections;
    private final CollectionMapper mapper;
    private final ProductRepository products;
    private final ProductMapper productMapper;

    public CollectionService(CollectionRepository collections, CollectionMapper mapper,
                             ProductRepository products, ProductMapper productMapper) {
        this.collections = collections;
        this.mapper = mapper;
        this.products = products;
        this.productMapper = productMapper;
    }

    @Transactional(readOnly = true)
    public Page<CollectionSummary> list(int page, int size, String type) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<CollectionEntity> spec = (root, query, cb) ->
                type != null && !type.isBlank()
                        ? cb.equal(root.get("type"), type)
                        : cb.conjunction();
        return collections.findAll(spec, pageable).map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public CollectionDetail get(UUID id) {
        CollectionEntity c = find(id);
        return mapper.toDetail(c, resolveProducts(c));
    }

    @Transactional
    public CollectionSummary create(CreateCollectionRequest req) {
        if (collections.existsBySlug(req.getSlug())) {
            throw BusinessException.conflict("SLUG_TAKEN", "Collection slug already in use: " + req.getSlug());
        }
        CollectionEntity c = new CollectionEntity();
        c.setTitle(req.getTitle());
        c.setSlug(req.getSlug());
        c.setDescription(req.getDescription());
        c.setType(req.getType() != null ? req.getType().getValue() : "manual");
        c.setImageUrl(req.getImageUrl());
        c.setRules(asMap(req.getRules()));
        c.setPublished(req.getIsPublished() == null || req.getIsPublished());
        collections.saveAndFlush(c);
        return mapper.toSummary(c);
    }

    @Transactional
    public CollectionSummary update(UUID id, UpdateCollectionRequest req) {
        CollectionEntity c = find(id);
        if (req.getTitle() != null) {
            c.setTitle(req.getTitle());
        }
        if (req.getDescription() != null) {
            c.setDescription(req.getDescription());
        }
        if (req.getImageUrl() != null) {
            c.setImageUrl(req.getImageUrl());
        }
        if (req.getIsPublished() != null) {
            c.setPublished(req.getIsPublished());
        }
        return mapper.toSummary(c);
    }

    @Transactional
    public void delete(UUID id) {
        // Membership rows cascade; the referenced products themselves are NOT deleted.
        collections.delete(find(id));
    }

    /** Appends the given products (skipping ones already present) to a collection; returns how many were added. */
    @Transactional
    public int addProducts(UUID id, List<UUID> productIds) {
        CollectionEntity c = find(id);
        Set<UUID> existing = new HashSet<>();
        c.getProducts().forEach(cp -> existing.add(cp.getProductId()));
        int position = c.getProducts().size();
        int added = 0;
        for (UUID productId : nullSafe(productIds)) {
            if (existing.contains(productId)) {
                continue;
            }
            if (!products.existsById(productId)) {
                throw BusinessException.notFound("Product not found: " + productId);
            }
            CollectionProductEntity membership = new CollectionProductEntity();
            membership.setProductId(productId);
            membership.setPosition(position++);
            c.addProduct(membership);
            existing.add(productId);
            added++;
        }
        return added;
    }

    @Transactional
    public void removeProduct(UUID id, UUID productId) {
        CollectionEntity c = find(id);
        boolean removed = c.getProducts().removeIf(cp -> cp.getProductId().equals(productId));
        if (!removed) {
            throw BusinessException.notFound("Product " + productId + " is not in collection " + id);
        }
    }

    /** Reorders membership to match the given id order; ids not in the collection are ignored. */
    @Transactional
    public void reorder(UUID id, List<UUID> productIds) {
        CollectionEntity c = find(id);
        Map<UUID, CollectionProductEntity> byProduct = new LinkedHashMap<>();
        c.getProducts().forEach(cp -> byProduct.put(cp.getProductId(), cp));
        int position = 0;
        for (UUID productId : nullSafe(productIds)) {
            CollectionProductEntity membership = byProduct.get(productId);
            if (membership != null) {
                membership.setPosition(position++);
            }
        }
    }

    // ---- helpers -------------------------------------------------------------

    private List<ProductSummary> resolveProducts(CollectionEntity c) {
        List<UUID> orderedIds = c.getProducts().stream().map(CollectionProductEntity::getProductId).toList();
        if (orderedIds.isEmpty()) {
            return List.of();
        }
        Map<UUID, ProductEntity> byId = new LinkedHashMap<>();
        products.findAllById(orderedIds).forEach(p -> byId.put(p.getId(), p));
        List<ProductSummary> summaries = new ArrayList<>();
        for (UUID productId : orderedIds) {
            ProductEntity product = byId.get(productId);
            if (product != null) {
                summaries.add(productMapper.toSummary(product));
            }
        }
        return summaries;
    }

    private CollectionEntity find(UUID id) {
        return collections.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Collection not found: " + id));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object rules) {
        return rules instanceof Map<?, ?> map ? (Map<String, Object>) map : null;
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list != null ? list : List.of();
    }
}
