package com.merchie.modules.settings.service;

import com.merchie.api.model.StoreSettings;
import com.merchie.api.model.UpdateGeneralSettingsRequest;
import com.merchie.api.model.UpdateShippingRequest;
import com.merchie.api.model.UpdateTaxRequest;
import com.merchie.modules.settings.entity.StoreSettingsEntity;
import com.merchie.modules.settings.mapper.StoreSettingsMapper;
import com.merchie.modules.settings.repository.StoreSettingsRepository;
import com.merchie.storage.StorageService;
import com.merchie.storage.StoredFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * Store-settings business logic. There is a single settings row per tenant DB,
 * created lazily on first access. Shipping/tax editors POST their own free-form
 * structures, persisted as jsonb; the logo upload goes through {@link StorageService}.
 */
@Service
public class StoreSettingsService {

    private final StoreSettingsRepository settings;
    private final StoreSettingsMapper mapper;
    private final StorageService storage;
    private final ObjectMapper objectMapper;

    public StoreSettingsService(StoreSettingsRepository settings, StoreSettingsMapper mapper,
                                StorageService storage, ObjectMapper objectMapper) {
        this.settings = settings;
        this.mapper = mapper;
        this.storage = storage;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public StoreSettings get() {
        return mapper.toSettings(getOrCreate());
    }

    @Transactional
    public StoreSettings updateGeneral(UpdateGeneralSettingsRequest req) {
        StoreSettingsEntity s = getOrCreate();
        if (req.getName() != null) {
            s.setName(req.getName());
        }
        if (req.getTagline() != null) {
            s.setTagline(req.getTagline());
        }
        if (req.getContactEmail() != null) {
            s.setContactEmail(req.getContactEmail());
        }
        if (req.getContactPhone() != null) {
            s.setContactPhone(req.getContactPhone());
        }
        if (req.getCurrency() != null) {
            s.setCurrency(req.getCurrency());
        }
        if (req.getLanguage() != null) {
            s.setLanguage(req.getLanguage());
        }
        if (req.getTimezone() != null) {
            s.setTimezone(req.getTimezone());
        }
        return mapper.toSettings(s);
    }

    @Transactional
    public Object getShipping() {
        Map<String, Object> shipping = getOrCreate().getShippingSettings();
        return shipping != null ? shipping : Map.of();
    }

    @Transactional
    public Object updateShipping(UpdateShippingRequest req) {
        StoreSettingsEntity s = getOrCreate();
        Map<String, Object> shipping = toMap(req);
        s.setShippingSettings(shipping);
        return shipping;
    }

    @Transactional
    public Object getTax() {
        Map<String, Object> tax = getOrCreate().getTaxSettings();
        return tax != null ? tax : Map.of();
    }

    @Transactional
    public Object updateTax(UpdateTaxRequest req) {
        StoreSettingsEntity s = getOrCreate();
        Map<String, Object> tax = toMap(req);
        s.setTaxSettings(tax);
        return tax;
    }

    @Transactional
    public StoreSettings uploadLogo(MultipartFile file) {
        StoreSettingsEntity s = getOrCreate();
        StoredFile stored = storage.store(file, "branding");
        s.setLogoUrl(stored.url());
        return mapper.toSettings(s);
    }

    // ---- helpers -------------------------------------------------------------

    private StoreSettingsEntity getOrCreate() {
        return settings.findFirstByOrderByCreatedAtAsc()
                .orElseGet(() -> settings.saveAndFlush(new StoreSettingsEntity()));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object request) {
        return objectMapper.convertValue(request, Map.class);
    }
}
