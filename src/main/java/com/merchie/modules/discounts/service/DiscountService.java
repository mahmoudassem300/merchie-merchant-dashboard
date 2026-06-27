package com.merchie.modules.discounts.service;

import com.merchie.api.model.BulkGenerateDiscountsRequest;
import com.merchie.api.model.CreateDiscountRequest;
import com.merchie.api.model.Discount;
import com.merchie.api.model.UpdateDiscountRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.modules.discounts.entity.DiscountEntity;
import com.merchie.modules.discounts.mapper.DiscountMapper;
import com.merchie.modules.discounts.repository.DiscountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Discount business logic against the current tenant's database. Codes are unique
 * per tenant; bulk generation produces unique {@code prefix + random} codes that
 * share the request's settings.
 */
@Service
public class DiscountService {

    /** Unambiguous alphabet for generated codes (no easily-confused 0/O, 1/I). */
    private static final char[] CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int GENERATED_SUFFIX_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final DiscountRepository discounts;
    private final DiscountMapper mapper;

    public DiscountService(DiscountRepository discounts, DiscountMapper mapper) {
        this.discounts = discounts;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<Discount> list(int page, int size, Boolean isActive) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<DiscountEntity> spec = (root, query, cb) ->
                isActive != null ? cb.equal(root.get("isActive"), isActive) : cb.conjunction();
        return discounts.findAll(spec, pageable).map(mapper::toDiscount);
    }

    @Transactional(readOnly = true)
    public Discount get(UUID id) {
        return mapper.toDiscount(find(id));
    }

    @Transactional
    public Discount create(CreateDiscountRequest req) {
        String code = req.getCode() != null ? req.getCode().trim() : null;
        if (code != null && discounts.existsByCode(code)) {
            throw BusinessException.conflict("CODE_TAKEN", "Discount code already in use: " + code);
        }
        DiscountEntity d = new DiscountEntity();
        mapper.applyRequest(d, req);
        discounts.saveAndFlush(d);
        return mapper.toDiscount(d);
    }

    @Transactional
    public Discount update(UUID id, UpdateDiscountRequest req) {
        DiscountEntity d = find(id);
        if (req.getCode() != null) {
            String code = req.getCode().trim();
            if (!code.equals(d.getCode()) && discounts.existsByCode(code)) {
                throw BusinessException.conflict("CODE_TAKEN", "Discount code already in use: " + code);
            }
        }
        mapper.applyUpdate(d, req);
        return mapper.toDiscount(d);
    }

    @Transactional
    public void deactivate(UUID id) {
        find(id).setActive(false);
    }

    /** Creates {@code count} unique discount codes sharing the request settings; returns the codes. */
    @Transactional
    public List<String> bulkGenerate(BulkGenerateDiscountsRequest req) {
        String prefix = req.getPrefix() != null ? req.getPrefix().trim() : "";
        int count = req.getCount() != null ? req.getCount() : 0;
        String type = req.getType().getValue();
        String appliesTo = req.getAppliesTo() != null ? req.getAppliesTo().getValue() : "all";

        Set<String> batchCodes = new HashSet<>();
        List<DiscountEntity> batch = new ArrayList<>(count);
        List<String> codes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String code = uniqueCode(prefix, batchCodes);
            batchCodes.add(code);
            DiscountEntity d = new DiscountEntity();
            d.setCode(code);
            d.setType(type);
            if (req.getValue() != null) {
                d.setValue(req.getValue());
            }
            d.setAppliesTo(appliesTo);
            d.setMinOrderAmount(req.getMinOrderAmount());
            d.setUsageLimit(req.getUsageLimit());
            d.setStartsAt(req.getStartsAt());
            d.setEndsAt(req.getEndsAt());
            batch.add(d);
            codes.add(code);
        }
        discounts.saveAll(batch);
        return codes;
    }

    // ---- helpers -------------------------------------------------------------

    private String uniqueCode(String prefix, Set<String> batchCodes) {
        String code;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < GENERATED_SUFFIX_LENGTH; i++) {
                sb.append(CODE_ALPHABET[RANDOM.nextInt(CODE_ALPHABET.length)]);
            }
            code = sb.toString();
        } while (batchCodes.contains(code) || discounts.existsByCode(code));
        return code;
    }

    private DiscountEntity find(UUID id) {
        return discounts.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Discount not found: " + id));
    }
}
