package com.merchie.modules.settings.web;

import com.merchie.api.MerchantSettingsApiDelegate;
import com.merchie.api.model.SettingsSectionResponse;
import com.merchie.api.model.StoreSettingsResponse;
import com.merchie.api.model.UpdateGeneralSettingsRequest;
import com.merchie.api.model.UpdateShippingRequest;
import com.merchie.api.model.UpdateTaxRequest;
import com.merchie.modules.settings.service.StoreSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implements the generated {@link MerchantSettingsApiDelegate}, mapping HTTP DTOs
 * to/from {@link StoreSettingsService}. General settings + logo return the full
 * {@code StoreSettings}; the shipping/tax sections return their free-form blob.
 */
@Service
public class MerchantSettingsApiDelegateImpl implements MerchantSettingsApiDelegate {

    private final StoreSettingsService settingsService;

    public MerchantSettingsApiDelegateImpl(StoreSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @Override
    public ResponseEntity<StoreSettingsResponse> getStoreSettings() {
        return ResponseEntity.ok(new StoreSettingsResponse().success(true).data(settingsService.get()));
    }

    @Override
    public ResponseEntity<StoreSettingsResponse> updateGeneralSettings(UpdateGeneralSettingsRequest req) {
        return ResponseEntity.ok(new StoreSettingsResponse().success(true).data(settingsService.updateGeneral(req)));
    }

    @Override
    public ResponseEntity<SettingsSectionResponse> getShippingSettings() {
        return ResponseEntity.ok(new SettingsSectionResponse().success(true).data(settingsService.getShipping()));
    }

    @Override
    public ResponseEntity<SettingsSectionResponse> updateShippingSettings(UpdateShippingRequest req) {
        return ResponseEntity.ok(new SettingsSectionResponse().success(true).data(settingsService.updateShipping(req)));
    }

    @Override
    public ResponseEntity<SettingsSectionResponse> getTaxSettings() {
        return ResponseEntity.ok(new SettingsSectionResponse().success(true).data(settingsService.getTax()));
    }

    @Override
    public ResponseEntity<SettingsSectionResponse> updateTaxSettings(UpdateTaxRequest req) {
        return ResponseEntity.ok(new SettingsSectionResponse().success(true).data(settingsService.updateTax(req)));
    }

    @Override
    public ResponseEntity<StoreSettingsResponse> uploadStoreLogo(MultipartFile file) {
        return ResponseEntity.ok(new StoreSettingsResponse().success(true).data(settingsService.uploadLogo(file)));
    }
}
