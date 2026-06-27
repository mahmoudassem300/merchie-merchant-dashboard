package com.merchie.modules.inventory.web;

import com.merchie.api.MerchantInventoryApiDelegate;
import com.merchie.api.model.AdjustInventoryRequest;
import com.merchie.api.model.CreateLocationRequest;
import com.merchie.api.model.InventoryAdjustment;
import com.merchie.api.model.InventoryAdjustmentListResponse;
import com.merchie.api.model.InventoryAdjustmentListResponseData;
import com.merchie.api.model.InventoryAdjustmentResponse;
import com.merchie.api.model.InventoryLevel;
import com.merchie.api.model.InventoryLevelListResponse;
import com.merchie.api.model.InventoryLevelListResponseData;
import com.merchie.api.model.InventoryLocationListResponse;
import com.merchie.api.model.InventoryLocationResponse;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.UpdateLocationRequest;
import com.merchie.modules.inventory.service.InventoryService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantInventoryApiDelegate}, mapping HTTP DTOs
 * to/from {@link InventoryService}.
 */
@Service
public class MerchantInventoryApiDelegateImpl implements MerchantInventoryApiDelegate {

    private final InventoryService inventory;

    public MerchantInventoryApiDelegateImpl(InventoryService inventory) {
        this.inventory = inventory;
    }

    @Override
    public ResponseEntity<InventoryLocationListResponse> listInventoryLocations() {
        return ResponseEntity.ok(new InventoryLocationListResponse()
                .success(true).data(inventory.listLocations()));
    }

    @Override
    public ResponseEntity<InventoryLocationResponse> createInventoryLocation(CreateLocationRequest req) {
        return ResponseEntity.status(201).body(new InventoryLocationResponse()
                .success(true).data(inventory.createLocation(req)));
    }

    @Override
    public ResponseEntity<InventoryLocationResponse> getInventoryLocation(UUID id) {
        return ResponseEntity.ok(new InventoryLocationResponse()
                .success(true).data(inventory.getLocation(id)));
    }

    @Override
    public ResponseEntity<InventoryLocationResponse> updateInventoryLocation(UUID id, UpdateLocationRequest req) {
        return ResponseEntity.ok(new InventoryLocationResponse()
                .success(true).data(inventory.updateLocation(id, req)));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteInventoryLocation(UUID id) {
        inventory.deleteLocation(id);
        return ResponseEntity.ok(new ModelApiResponse()
                .success(true).message("Location deleted").timestamp(OffsetDateTime.now()));
    }

    @Override
    public ResponseEntity<InventoryLevelListResponse> listInventoryLevels(Integer page, Integer size,
                                                                          UUID locationId, Boolean lowStock,
                                                                          String search) {
        Page<InventoryLevel> result = inventory.listLevels(
                page != null ? page : 0,
                size != null ? size : 20,
                locationId, lowStock, search);
        InventoryLevelListResponseData data = new InventoryLevelListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new InventoryLevelListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<InventoryAdjustmentResponse> adjustInventory(AdjustInventoryRequest req) {
        return ResponseEntity.status(201).body(new InventoryAdjustmentResponse()
                .success(true).data(inventory.adjust(req)));
    }

    @Override
    public ResponseEntity<InventoryAdjustmentListResponse> listInventoryAdjustments(Integer page, Integer size,
                                                                                    UUID variantId, UUID locationId) {
        Page<InventoryAdjustment> result = inventory.listAdjustments(
                page != null ? page : 0,
                size != null ? size : 20,
                variantId, locationId);
        InventoryAdjustmentListResponseData data = new InventoryAdjustmentListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new InventoryAdjustmentListResponse().success(true).data(data));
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
}
