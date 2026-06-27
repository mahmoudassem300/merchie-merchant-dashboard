package com.merchie.modules.products.service;

import com.merchie.api.model.CreateProductOptionRequest;
import com.merchie.api.model.CreateProductRequest;
import com.merchie.api.model.CreateVariantRequest;
import com.merchie.api.model.ProductBulkActionRequest;
import com.merchie.api.model.ProductDetail;
import com.merchie.api.model.ProductImage;
import com.merchie.api.model.ProductStatus;
import com.merchie.api.model.ProductSummary;
import com.merchie.api.model.ProductVariant;
import com.merchie.api.model.UpdateVariantRequest;
import com.merchie.api.model.UpdateProductRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.content.AiContentService;
import com.merchie.content.ProductDescriptionPrompt;
import com.merchie.csv.CsvReader;
import com.merchie.csv.CsvWriter;
import com.merchie.modules.products.entity.ProductEntity;
import com.merchie.modules.products.entity.ProductImageEntity;
import com.merchie.modules.products.entity.ProductOptionEntity;
import com.merchie.modules.products.entity.ProductVariantEntity;
import com.merchie.modules.collections.repository.CollectionProductRepository;
import com.merchie.modules.products.mapper.ProductMapper;
import com.merchie.modules.products.repository.ProductRepository;
import com.merchie.modules.products.repository.ProductVariantRepository;
import com.merchie.storage.StorageService;
import com.merchie.storage.StoredFile;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Product catalog business logic against the current tenant's database. Entity⇄DTO
 * conversion is delegated to {@link ProductMapper} and performed inside these
 * transactions, so lazy child collections (variants/options/images) load safely
 * before the result leaves the service.
 */
@Service
public class ProductService {

    private final ProductRepository products;
    private final ProductVariantRepository variants;
    private final ProductMapper mapper;
    private final CollectionProductRepository collectionProducts;
    private final StorageService storage;
    private final AiContentService aiContent;

    public ProductService(ProductRepository products, ProductVariantRepository variants, ProductMapper mapper,
                          CollectionProductRepository collectionProducts, StorageService storage,
                          AiContentService aiContent) {
        this.products = products;
        this.variants = variants;
        this.mapper = mapper;
        this.collectionProducts = collectionProducts;
        this.storage = storage;
        this.aiContent = aiContent;
    }

    @Transactional(readOnly = true)
    public Page<ProductSummary> list(int page, int size, String search, String sortBy, String sortDir,
                                     ProductStatus status, UUID collectionId) {
        Pageable pageable = PageRequest.of(page, size, buildSort(sortBy, sortDir));
        String statusValue = status != null ? status.getValue() : null;
        String searchValue = (search != null && !search.isBlank()) ? search.trim().toLowerCase() : null;
        // Restrict to a collection's members when collectionId is given. An empty
        // membership short-circuits to an empty page (an `in ()` predicate is invalid).
        List<UUID> collectionMemberIds = collectionId != null
                ? collectionProducts.findProductIdsByCollectionId(collectionId)
                : null;
        if (collectionMemberIds != null && collectionMemberIds.isEmpty()) {
            return Page.empty(pageable);
        }
        Specification<ProductEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (statusValue != null) {
                predicates.add(cb.equal(root.get("status"), statusValue));
            }
            if (searchValue != null) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + searchValue + "%"));
            }
            if (collectionMemberIds != null) {
                predicates.add(root.get("id").in(collectionMemberIds));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return products.findAll(spec, pageable).map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public ProductDetail get(UUID id) {
        return mapper.toDetail(find(id));
    }

    @Transactional
    public ProductSummary create(CreateProductRequest req) {
        ProductEntity p = new ProductEntity();
        p.setTitle(req.getTitle());
        p.setSlug(uniqueSlug(req.getTitle()));
        p.setDescription(req.getDescription());
        p.setVendor(req.getVendor());
        p.setProductType(req.getProductType());
        p.setStatus(req.getStatus() != null ? req.getStatus().getValue() : "draft");
        p.setSeoTitle(req.getSeoTitle());
        p.setSeoDescription(req.getSeoDescription());
        p.setPublishedAt(req.getPublishedAt());
        if (req.getTags() != null) {
            p.setTags(new ArrayList<>(req.getTags()));
        }
        int optionPos = 0;
        for (CreateProductOptionRequest optionReq : nullSafe(req.getOptions())) {
            ProductOptionEntity option = mapper.newOption(optionReq);
            option.setPosition(optionPos++);
            p.addOption(option);
        }
        int variantPos = 0;
        for (CreateVariantRequest variantReq : nullSafe(req.getVariants())) {
            ProductVariantEntity variant = mapper.newVariant(variantReq);
            variant.setPosition(variantPos++);
            p.addVariant(variant);
        }
        // Flush so @CreationTimestamp/@UpdateTimestamp are populated before mapping.
        products.saveAndFlush(p);
        return mapper.toSummary(p);
    }

    @Transactional
    public ProductSummary update(UUID id, UpdateProductRequest req) {
        ProductEntity p = find(id);
        if (req.getTitle() != null) {
            p.setTitle(req.getTitle());
        }
        if (req.getDescription() != null) {
            p.setDescription(req.getDescription());
        }
        if (req.getVendor() != null) {
            p.setVendor(req.getVendor());
        }
        if (req.getProductType() != null) {
            p.setProductType(req.getProductType());
        }
        if (req.getTags() != null) {
            p.setTags(new ArrayList<>(req.getTags()));
        }
        if (req.getStatus() != null) {
            p.setStatus(req.getStatus().getValue());
        }
        if (req.getSeoTitle() != null) {
            p.setSeoTitle(req.getSeoTitle());
        }
        if (req.getSeoDescription() != null) {
            p.setSeoDescription(req.getSeoDescription());
        }
        if (req.getPublishedAt() != null) {
            p.setPublishedAt(req.getPublishedAt());
        }
        return mapper.toSummary(p);
    }

    /** Archive (soft delete): the product stays queryable but in {@code archived} status. */
    @Transactional
    public void archive(UUID id) {
        find(id).setStatus("archived");
    }

    /** Applies a bulk status change (or hard delete) to the given products; returns the affected count. */
    @Transactional
    public int bulk(ProductBulkActionRequest req) {
        List<UUID> ids = req.getIds();
        String action = req.getAction().getValue();
        if ("delete".equals(action)) {
            products.deleteAllById(ids);
            return ids.size();
        }
        String status = switch (action) {
            case "activate" -> "active";
            case "draft" -> "draft";
            case "archive" -> "archived";
            default -> throw BusinessException.unprocessable("INVALID_BULK_ACTION", "Unknown action: " + action);
        };
        List<ProductEntity> found = products.findAllById(ids);
        found.forEach(p -> p.setStatus(status));
        products.saveAll(found);
        return found.size();
    }

    @Transactional
    public ProductVariant addVariant(UUID productId, CreateVariantRequest req) {
        ProductEntity p = find(productId);
        ProductVariantEntity variant = mapper.newVariant(req);
        variant.setPosition(p.getVariants().size());
        p.addVariant(variant);
        // Flush (not save) so the cascade persists the new child onto THIS instance and
        // its generated id is populated. saveAndFlush would merge the managed parent and
        // assign the id to a copy, leaving `variant` id-less (see BUG-1).
        products.flush();
        return mapper.toVariant(variant);
    }

    @Transactional
    public ProductVariant updateVariant(UUID productId, UUID variantId, UpdateVariantRequest req) {
        ProductVariantEntity variant = requireVariant(productId, variantId);
        mapper.applyVariantUpdate(variant, req);
        return mapper.toVariant(variant);
    }

    @Transactional
    public void deleteVariant(UUID productId, UUID variantId) {
        variants.delete(requireVariant(productId, variantId));
    }

    @Transactional
    public ProductImage addImage(UUID productId, MultipartFile file, String alt) {
        ProductEntity p = find(productId);
        StoredFile stored = storage.store(file, "products");
        ProductImageEntity image = new ProductImageEntity();
        image.setUrl(stored.url());
        image.setAlt(alt);
        image.setPosition(p.getImages().size());
        p.addImage(image);
        // Flush (not save) so the cascade persists the new child onto THIS instance and
        // its generated id is populated (see BUG-1 in addVariant).
        products.flush();
        return mapper.toImage(image);
    }

    @Transactional
    public void deleteImage(UUID productId, UUID imageId) {
        ProductEntity p = find(productId);
        ProductImageEntity image = p.getImages().stream()
                .filter(i -> i.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> BusinessException.notFound("Image not found: " + imageId));
        // Best-effort removal of the stored bytes; the DB row goes via orphanRemoval.
        storage.keyForUrl(image.getUrl()).ifPresent(storage::delete);
        p.getImages().remove(image);
    }

    /** Reorders a product's images to match the given id order; ids not on the product are ignored. */
    @Transactional
    public void reorderImages(UUID productId, List<UUID> imageIds) {
        ProductEntity p = find(productId);
        Map<UUID, ProductImageEntity> byId = new LinkedHashMap<>();
        p.getImages().forEach(i -> byId.put(i.getId(), i));
        int position = 0;
        for (UUID imageId : nullSafe(imageIds)) {
            ProductImageEntity image = byId.get(imageId);
            if (image != null) {
                image.setPosition(position++);
            }
        }
    }

    /** Generates (but does not persist) a marketing description for the product. */
    @Transactional(readOnly = true)
    public String generateDescription(UUID id, String language) {
        ProductEntity p = find(id);
        return aiContent.generateProductDescription(new ProductDescriptionPrompt(
                p.getTitle(), p.getProductType(), p.getVendor(), p.getTags(), language));
    }

    @Transactional(readOnly = true)
    public byte[] exportCsv(ProductStatus status) {
        String statusValue = status != null ? status.getValue() : null;
        Specification<ProductEntity> spec = (root, query, cb) ->
                statusValue != null ? cb.equal(root.get("status"), statusValue) : cb.conjunction();
        CsvWriter csv = new CsvWriter().row("id", "title", "slug", "status", "vendor", "productType",
                "tags", "variantCount", "minPrice", "maxPrice", "totalInventory", "createdAt");
        for (ProductEntity p : products.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"))) {
            ProductSummary s = mapper.toSummary(p);
            csv.row(s.getId(), s.getTitle(), s.getSlug(),
                    s.getStatus() != null ? s.getStatus().getValue() : "",
                    s.getVendor(), s.getProductType(),
                    s.getTags() != null ? String.join("|", s.getTags()) : "",
                    s.getVariantCount(), s.getMinPrice(), s.getMaxPrice(), s.getTotalInventory(), s.getCreatedAt());
        }
        return csv.toBytes();
    }

    /**
     * Imports products from a CSV (headers: {@code title} [, description, vendor, productType,
     * status, price]); creates one product per row and returns how many were created.
     */
    @Transactional
    public int importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.unprocessable("EMPTY_FILE", "No CSV file was provided");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read the uploaded CSV", e);
        }
        int created = 0;
        for (Map<String, String> row : CsvReader.parse(bytes)) {
            String title = row.get("title");
            if (title == null || title.isBlank()) {
                continue;
            }
            CreateProductRequest req = new CreateProductRequest();
            req.setTitle(title.trim());
            req.setDescription(row.get("description"));
            req.setVendor(row.get("vendor"));
            req.setProductType(row.get("producttype"));
            ProductStatus status = parseStatus(row.get("status"));
            if (status != null) {
                req.setStatus(status);
            }
            CreateVariantRequest variant = parsePriceVariant(row.get("price"));
            if (variant != null) {
                req.setVariants(List.of(variant));
            }
            create(req);
            created++;
        }
        return created;
    }

    // ---- helpers -------------------------------------------------------------

    private ProductEntity find(UUID id) {
        return products.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Product not found: " + id));
    }

    private ProductVariantEntity requireVariant(UUID productId, UUID variantId) {
        return variants.findByIdAndProductId(variantId, productId)
                .orElseThrow(() -> BusinessException.notFound("Variant not found: " + variantId));
    }

    private Sort buildSort(String sortBy, String sortDir) {
        String property = switch (sortBy == null ? "" : sortBy) {
            case "title" -> "title";
            case "updatedAt" -> "updatedAt";
            default -> "createdAt";
        };
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }

    private String uniqueSlug(String title) {
        String base = slugify(title);
        if (base.isEmpty()) {
            base = "product";
        }
        String candidate = base;
        int suffix = 2;
        while (products.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list != null ? list : List.of();
    }

    private ProductStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ProductStatus.fromValue(value.trim().toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private CreateVariantRequest parsePriceVariant(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new CreateVariantRequest().price(Double.parseDouble(value.trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
