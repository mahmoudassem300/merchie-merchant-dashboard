package com.merchie.modules.collections.web;

import com.merchie.api.MerchantCollectionsApiDelegate;
import com.merchie.api.model.CollectionDetailResponse;
import com.merchie.api.model.CollectionListResponse;
import com.merchie.api.model.CollectionListResponseData;
import com.merchie.api.model.CollectionProductIds;
import com.merchie.api.model.CollectionResponse;
import com.merchie.api.model.CollectionSummary;
import com.merchie.api.model.CreateCollectionRequest;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.UpdateCollectionRequest;
import com.merchie.modules.collections.service.CollectionService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantCollectionsApiDelegate}, mapping HTTP DTOs
 * to/from {@link CollectionService}. All endpoints are MVP-implemented (no infra
 * dependencies); automated-collection rule evaluation is stored but not yet applied.
 */
@Service
public class MerchantCollectionsApiDelegateImpl implements MerchantCollectionsApiDelegate {

    private final CollectionService collectionService;

    public MerchantCollectionsApiDelegateImpl(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @Override
    public ResponseEntity<CollectionListResponse> listCollections(Integer page, Integer size, String type) {
        Page<CollectionSummary> result = collectionService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                type);
        CollectionListResponseData data = new CollectionListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new CollectionListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<CollectionResponse> createCollection(CreateCollectionRequest req) {
        CollectionSummary created = collectionService.create(req);
        CollectionResponse body = new CollectionResponse().success(true).message("Collection created").data(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Override
    public ResponseEntity<CollectionDetailResponse> getCollectionById(UUID id) {
        return ResponseEntity.ok(new CollectionDetailResponse().success(true).data(collectionService.get(id)));
    }

    @Override
    public ResponseEntity<CollectionResponse> updateCollection(UUID id, UpdateCollectionRequest req) {
        CollectionSummary updated = collectionService.update(id, req);
        return ResponseEntity.ok(new CollectionResponse().success(true).message("Collection updated").data(updated));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteCollection(UUID id) {
        collectionService.delete(id);
        return ResponseEntity.ok(ok("Collection deleted"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> addProductsToCollection(UUID id, CollectionProductIds req) {
        int added = collectionService.addProducts(id, req.getProductIds());
        return ResponseEntity.ok(ok(added + " product(s) added"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> removeProductFromCollection(UUID id, UUID productId) {
        collectionService.removeProduct(id, productId);
        return ResponseEntity.ok(ok("Product removed from collection"));
    }

    @Override
    public ResponseEntity<ModelApiResponse> reorderCollectionProducts(UUID id, CollectionProductIds req) {
        collectionService.reorder(id, req.getProductIds());
        return ResponseEntity.ok(ok("Collection products reordered"));
    }

    private PageMeta toPageMeta(Page<?> page) {
        return new PageMeta()
                .totalItems(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .pageSize(page.getSize())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious());
    }

    private ModelApiResponse ok(String message) {
        return new ModelApiResponse().success(true).message(message).timestamp(OffsetDateTime.now());
    }
}
