package com.merchie.modules.settings.mapper;

import com.merchie.api.model.Address;
import com.merchie.api.model.StoreSettings;
import com.merchie.modules.settings.entity.StoreSettingsEntity;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * Converts the store-settings entity to the generated {@link StoreSettings} model.
 * The jsonb {@code address} blob is converted to the shared {@code Address} model
 * via Jackson; {@code shippingSettings}/{@code taxSettings} are echoed as-is.
 */
@Component
public class StoreSettingsMapper {

    private final ObjectMapper objectMapper;

    public StoreSettingsMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public StoreSettings toSettings(StoreSettingsEntity s) {
        return new StoreSettings()
                .id(s.getId())
                .name(s.getName())
                .tagline(s.getTagline())
                .contactEmail(s.getContactEmail())
                .contactPhone(s.getContactPhone())
                .logoUrl(s.getLogoUrl())
                .faviconUrl(s.getFaviconUrl())
                .currency(s.getCurrency())
                .language(s.getLanguage())
                .timezone(s.getTimezone())
                .address(toAddress(s.getAddress()))
                .shippingSettings(s.getShippingSettings())
                .taxSettings(s.getTaxSettings());
    }

    private Address toAddress(Map<String, Object> address) {
        return address != null ? objectMapper.convertValue(address, Address.class) : null;
    }
}
