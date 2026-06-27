package com.merchie.modules.discounts.web;

import com.merchie.api.MerchantDiscountsApiDelegate;
import com.merchie.api.model.BulkGenerateDiscounts201Response;
import com.merchie.api.model.BulkGenerateDiscounts201ResponseData;
import com.merchie.api.model.BulkGenerateDiscountsRequest;
import com.merchie.api.model.CreateDiscount201Response;
import com.merchie.api.model.CreateDiscountRequest;
import com.merchie.api.model.Discount;
import com.merchie.api.model.DiscountListResponse;
import com.merchie.api.model.DiscountListResponseData;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.PageMeta;
import com.merchie.api.model.UpdateDiscountRequest;
import com.merchie.modules.discounts.service.DiscountService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantDiscountsApiDelegate}, mapping HTTP DTOs
 * to/from {@link DiscountService}. All endpoints are MVP-implemented. The generator
 * deduplicated the identical create/get/update response bodies into the single
 * {@code CreateDiscount201Response} model.
 */
@Service
public class MerchantDiscountsApiDelegateImpl implements MerchantDiscountsApiDelegate {

    private final DiscountService discountService;

    public MerchantDiscountsApiDelegateImpl(DiscountService discountService) {
        this.discountService = discountService;
    }

    @Override
    public ResponseEntity<DiscountListResponse> listDiscounts(Integer page, Integer size, Boolean isActive) {
        Page<Discount> result = discountService.list(
                page != null ? page : 0,
                size != null ? size : 20,
                isActive);
        DiscountListResponseData data = new DiscountListResponseData()
                .items(result.getContent())
                .meta(toPageMeta(result));
        return ResponseEntity.ok(new DiscountListResponse().success(true).data(data));
    }

    @Override
    public ResponseEntity<CreateDiscount201Response> createDiscount(CreateDiscountRequest req) {
        Discount created = discountService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateDiscount201Response().success(true).data(created));
    }

    @Override
    public ResponseEntity<CreateDiscount201Response> getDiscountById(UUID id) {
        return ResponseEntity.ok(new CreateDiscount201Response().success(true).data(discountService.get(id)));
    }

    @Override
    public ResponseEntity<CreateDiscount201Response> updateDiscount(UUID id, UpdateDiscountRequest req) {
        Discount updated = discountService.update(id, req);
        return ResponseEntity.ok(new CreateDiscount201Response().success(true).data(updated));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deactivateDiscount(UUID id) {
        discountService.deactivate(id);
        return ResponseEntity.ok(ok("Discount deactivated"));
    }

    @Override
    public ResponseEntity<BulkGenerateDiscounts201Response> bulkGenerateDiscounts(BulkGenerateDiscountsRequest req) {
        List<String> codes = discountService.bulkGenerate(req);
        BulkGenerateDiscounts201ResponseData data = new BulkGenerateDiscounts201ResponseData()
                .generatedCount(codes.size())
                .codes(codes);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new BulkGenerateDiscounts201Response().success(true).data(data));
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
