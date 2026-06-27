package com.merchie.modules.collections.mapper;

import com.merchie.api.model.CollectionDetail;
import com.merchie.api.model.CollectionSummary;
import com.merchie.api.model.ProductSummary;
import com.merchie.modules.collections.entity.CollectionEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts collection entities to the generated API models. {@code productCount}
 * is derived from the loaded membership rows, so mapping must happen inside the
 * service transaction. The product summaries embedded in the detail are resolved
 * and mapped by the service (which owns the cross-module product lookup).
 */
@Component
public class CollectionMapper {

    public CollectionSummary toSummary(CollectionEntity c) {
        return new CollectionSummary()
                .id(c.getId())
                .title(c.getTitle())
                .slug(c.getSlug())
                .type(c.getType())
                .description(c.getDescription())
                .imageUrl(c.getImageUrl())
                .productCount(c.getProducts().size())
                .isPublished(c.isPublished())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt());
    }

    public CollectionDetail toDetail(CollectionEntity c, List<ProductSummary> products) {
        return new CollectionDetail()
                .id(c.getId())
                .title(c.getTitle())
                .slug(c.getSlug())
                .type(c.getType())
                .description(c.getDescription())
                .imageUrl(c.getImageUrl())
                .productCount(c.getProducts().size())
                .isPublished(c.isPublished())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .rules(c.getRules())
                .products(products);
    }
}
