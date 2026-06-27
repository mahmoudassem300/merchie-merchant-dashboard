package com.merchie.modules.builder.web;

import com.merchie.api.MerchantBuilderApiDelegate;
import com.merchie.api.model.CreatePageRequest;
import com.merchie.api.model.CreateStorePage201Response;
import com.merchie.api.model.GetBuilderPage200Response;
import com.merchie.api.model.GetNavigationMenus200Response;
import com.merchie.api.model.GetThemeSettings200Response;
import com.merchie.api.model.ListBuilderPages200Response;
import com.merchie.api.model.ListStorePages200Response;
import com.merchie.api.model.ModelApiResponse;
import com.merchie.api.model.SaveBuilderPageRequest;
import com.merchie.api.model.UpdateNavigationRequest;
import com.merchie.api.model.UpdatePageRequest;
import com.merchie.api.model.UpdateThemeRequest;
import com.merchie.modules.builder.service.BuilderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implements the generated {@link MerchantBuilderApiDelegate}, mapping HTTP DTOs
 * to/from {@link BuilderService}. Builder pages and navigation menus are upserted
 * by their natural key (slug / handle).
 */
@Service
public class MerchantBuilderApiDelegateImpl implements MerchantBuilderApiDelegate {

    private final BuilderService builderService;

    public MerchantBuilderApiDelegateImpl(BuilderService builderService) {
        this.builderService = builderService;
    }

    @Override
    public ResponseEntity<ListBuilderPages200Response> listBuilderPages() {
        return ResponseEntity.ok(new ListBuilderPages200Response()
                .success(true).data(builderService.listBuilderPages()));
    }

    @Override
    public ResponseEntity<GetBuilderPage200Response> getBuilderPage(String slug) {
        return ResponseEntity.ok(new GetBuilderPage200Response()
                .success(true).data(builderService.getBuilderPage(slug)));
    }

    @Override
    public ResponseEntity<GetBuilderPage200Response> saveBuilderPage(String slug, SaveBuilderPageRequest req) {
        return ResponseEntity.ok(new GetBuilderPage200Response()
                .success(true).data(builderService.saveBuilderPage(slug, req)));
    }

    @Override
    public ResponseEntity<GetThemeSettings200Response> getThemeSettings() {
        return ResponseEntity.ok(new GetThemeSettings200Response()
                .success(true).data(builderService.getTheme()));
    }

    @Override
    public ResponseEntity<GetThemeSettings200Response> updateThemeSettings(UpdateThemeRequest req) {
        return ResponseEntity.ok(new GetThemeSettings200Response()
                .success(true).data(builderService.updateTheme(req)));
    }

    @Override
    public ResponseEntity<ListStorePages200Response> listStorePages() {
        return ResponseEntity.ok(new ListStorePages200Response()
                .success(true).data(builderService.listStorePages()));
    }

    @Override
    public ResponseEntity<CreateStorePage201Response> createStorePage(CreatePageRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateStorePage201Response().success(true).data(builderService.createStorePage(req)));
    }

    @Override
    public ResponseEntity<CreateStorePage201Response> getStorePageById(UUID id) {
        return ResponseEntity.ok(new CreateStorePage201Response()
                .success(true).data(builderService.getStorePage(id)));
    }

    @Override
    public ResponseEntity<CreateStorePage201Response> updateStorePage(UUID id, UpdatePageRequest req) {
        return ResponseEntity.ok(new CreateStorePage201Response()
                .success(true).data(builderService.updateStorePage(id, req)));
    }

    @Override
    public ResponseEntity<ModelApiResponse> deleteStorePage(UUID id) {
        builderService.deleteStorePage(id);
        return ResponseEntity.ok(ok("Page deleted"));
    }

    @Override
    public ResponseEntity<GetNavigationMenus200Response> getNavigationMenus() {
        return ResponseEntity.ok(new GetNavigationMenus200Response()
                .success(true).data(builderService.getNavigationMenus()));
    }

    @Override
    public ResponseEntity<ModelApiResponse> updateNavigationMenu(String handle, UpdateNavigationRequest req) {
        builderService.updateNavigationMenu(handle, req);
        return ResponseEntity.ok(ok("Navigation updated"));
    }

    private ModelApiResponse ok(String message) {
        return new ModelApiResponse().success(true).message(message).timestamp(OffsetDateTime.now());
    }
}
