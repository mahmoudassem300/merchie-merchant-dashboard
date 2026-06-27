package com.merchie.modules.products.mapper;

import com.merchie.api.model.CreateProductOptionRequest;
import com.merchie.api.model.CreateVariantRequest;
import com.merchie.api.model.ProductDetail;
import com.merchie.api.model.ProductImage;
import com.merchie.api.model.ProductOption;
import com.merchie.api.model.ProductStatus;
import com.merchie.api.model.ProductSummary;
import com.merchie.api.model.ProductVariant;
import com.merchie.api.model.UpdateVariantRequest;
import com.merchie.modules.products.entity.ProductEntity;
import com.merchie.modules.products.entity.ProductImageEntity;
import com.merchie.modules.products.entity.ProductOptionEntity;
import com.merchie.modules.products.entity.ProductVariantEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts product entities to the generated API models and applies request DTOs
 * onto entities. Summary aggregates (price range, inventory, variant count,
 * primary image) are derived from the loaded child collections, so callers must
 * map inside the service transaction (the collections are lazy).
 */
@Component
public class ProductMapper {

    // ---- entity -> API model -------------------------------------------------

    public ProductSummary toSummary(ProductEntity p) {
        return new ProductSummary()
                .id(p.getId())
                .title(p.getTitle())
                .slug(p.getSlug())
                .status(toStatus(p.getStatus()))
                .vendor(p.getVendor())
                .productType(p.getProductType())
                .tags(new ArrayList<>(p.getTags()))
                .primaryImageUrl(primaryImageUrl(p))
                .variantCount(p.getVariants().size())
                .minPrice(minPrice(p))
                .maxPrice(maxPrice(p))
                .totalInventory(totalInventory(p))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt());
    }

    public ProductDetail toDetail(ProductEntity p) {
        return new ProductDetail()
                .id(p.getId())
                .title(p.getTitle())
                .slug(p.getSlug())
                .status(toStatus(p.getStatus()))
                .vendor(p.getVendor())
                .productType(p.getProductType())
                .tags(new ArrayList<>(p.getTags()))
                .primaryImageUrl(primaryImageUrl(p))
                .variantCount(p.getVariants().size())
                .minPrice(minPrice(p))
                .maxPrice(maxPrice(p))
                .totalInventory(totalInventory(p))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .description(p.getDescription())
                .seoTitle(p.getSeoTitle())
                .seoDescription(p.getSeoDescription())
                .publishedAt(p.getPublishedAt())
                .options(p.getOptions().stream().map(this::toOption).toList())
                .variants(p.getVariants().stream().map(this::toVariant).toList())
                .images(p.getImages().stream().map(this::toImage).toList());
    }

    public ProductVariant toVariant(ProductVariantEntity v) {
        return new ProductVariant()
                .id(v.getId())
                .title(v.getTitle())
                .price(v.getPrice())
                .compareAtPrice(v.getCompareAtPrice())
                .cost(v.getCost())
                .sku(v.getSku())
                .barcode(v.getBarcode())
                .trackInventory(v.isTrackInventory())
                .inventoryQuantity(v.getInventoryQuantity())
                .lowStockThreshold(v.getLowStockThreshold())
                .weight(v.getWeight())
                .weightUnit(v.getWeightUnit())
                .option1(v.getOption1())
                .option2(v.getOption2())
                .option3(v.getOption3())
                .position(v.getPosition());
    }

    public ProductOption toOption(ProductOptionEntity o) {
        return new ProductOption()
                .id(o.getId())
                .name(o.getName())
                .position(o.getPosition())
                .values(new ArrayList<>(o.getValues()));
    }

    public ProductImage toImage(ProductImageEntity i) {
        return new ProductImage()
                .id(i.getId())
                .url(i.getUrl())
                .alt(i.getAlt())
                .position(i.getPosition());
    }

    // ---- request DTO -> entity ----------------------------------------------

    public ProductVariantEntity newVariant(CreateVariantRequest req) {
        ProductVariantEntity v = new ProductVariantEntity();
        applyVariant(v, req);
        return v;
    }

    /** Full replace of a variant's mutable fields from the request. */
    public void applyVariant(ProductVariantEntity v, CreateVariantRequest req) {
        v.setTitle(req.getTitle());
        v.setPrice(req.getPrice());
        v.setCompareAtPrice(req.getCompareAtPrice());
        v.setCost(req.getCost());
        v.setSku(req.getSku());
        v.setBarcode(req.getBarcode());
        v.setTrackInventory(Boolean.TRUE.equals(req.getTrackInventory()));
        v.setInventoryQuantity(req.getInventoryQuantity() != null ? req.getInventoryQuantity() : 0);
        v.setLowStockThreshold(req.getLowStockThreshold());
        v.setWeight(req.getWeight());
        v.setWeightUnit(req.getWeightUnit() != null ? req.getWeightUnit().getValue() : "kg");
        v.setOption1(req.getOption1());
        v.setOption2(req.getOption2());
        v.setOption3(req.getOption3());
    }

    /**
     * Patch-style apply for variant updates: only non-null fields are written, so
     * omitted fields keep their stored values. Uses {@link UpdateVariantRequest}
     * (no required price, no defaults) — unlike {@link #applyVariant} (full replace
     * for create), whose generated defaults would reset trackInventory/qty/weightUnit.
     */
    public void applyVariantUpdate(ProductVariantEntity v, UpdateVariantRequest req) {
        if (req.getTitle() != null) {
            v.setTitle(req.getTitle());
        }
        if (req.getPrice() != null) {
            v.setPrice(req.getPrice());
        }
        if (req.getCompareAtPrice() != null) {
            v.setCompareAtPrice(req.getCompareAtPrice());
        }
        if (req.getCost() != null) {
            v.setCost(req.getCost());
        }
        if (req.getSku() != null) {
            v.setSku(req.getSku());
        }
        if (req.getBarcode() != null) {
            v.setBarcode(req.getBarcode());
        }
        if (req.getTrackInventory() != null) {
            v.setTrackInventory(req.getTrackInventory());
        }
        if (req.getInventoryQuantity() != null) {
            v.setInventoryQuantity(req.getInventoryQuantity());
        }
        if (req.getLowStockThreshold() != null) {
            v.setLowStockThreshold(req.getLowStockThreshold());
        }
        if (req.getWeight() != null) {
            v.setWeight(req.getWeight());
        }
        if (req.getWeightUnit() != null) {
            v.setWeightUnit(req.getWeightUnit().getValue());
        }
        if (req.getOption1() != null) {
            v.setOption1(req.getOption1());
        }
        if (req.getOption2() != null) {
            v.setOption2(req.getOption2());
        }
        if (req.getOption3() != null) {
            v.setOption3(req.getOption3());
        }
    }

    public ProductOptionEntity newOption(CreateProductOptionRequest req) {
        ProductOptionEntity o = new ProductOptionEntity();
        o.setName(req.getName());
        o.setValues(req.getValues() != null ? new ArrayList<>(req.getValues()) : new ArrayList<>());
        return o;
    }

    // ---- helpers -------------------------------------------------------------

    private ProductStatus toStatus(String status) {
        return status != null ? ProductStatus.fromValue(status) : null;
    }

    private String primaryImageUrl(ProductEntity p) {
        List<ProductImageEntity> images = p.getImages();
        return images.isEmpty() ? null : images.get(0).getUrl();
    }

    private Double minPrice(ProductEntity p) {
        return p.getVariants().stream()
                .map(ProductVariantEntity::getPrice)
                .filter(java.util.Objects::nonNull)
                .min(Double::compareTo)
                .orElse(null);
    }

    private Double maxPrice(ProductEntity p) {
        return p.getVariants().stream()
                .map(ProductVariantEntity::getPrice)
                .filter(java.util.Objects::nonNull)
                .max(Double::compareTo)
                .orElse(null);
    }

    private Integer totalInventory(ProductEntity p) {
        return p.getVariants().stream()
                .mapToInt(ProductVariantEntity::getInventoryQuantity)
                .sum();
    }
}
