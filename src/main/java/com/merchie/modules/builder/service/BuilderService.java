package com.merchie.modules.builder.service;

import com.merchie.api.model.BuilderPage;
import com.merchie.api.model.CreatePageRequest;
import com.merchie.api.model.GetNavigationMenus200ResponseDataInner;
import com.merchie.api.model.ListBuilderPages200ResponseDataInner;
import com.merchie.api.model.SaveBuilderPageRequest;
import com.merchie.api.model.StorePage;
import com.merchie.api.model.ThemeSettings;
import com.merchie.api.model.UpdateNavigationRequest;
import com.merchie.api.model.UpdatePageRequest;
import com.merchie.api.model.UpdateThemeRequest;
import com.merchie.common.error.BusinessException;
import com.merchie.modules.builder.entity.BuilderPageEntity;
import com.merchie.modules.builder.entity.NavigationMenuEntity;
import com.merchie.modules.builder.entity.StorePageEntity;
import com.merchie.modules.builder.entity.ThemeSettingsEntity;
import com.merchie.modules.builder.mapper.BuilderMapper;
import com.merchie.modules.builder.repository.BuilderPageRepository;
import com.merchie.modules.builder.repository.NavigationMenuRepository;
import com.merchie.modules.builder.repository.StorePageRepository;
import com.merchie.modules.builder.repository.ThemeSettingsRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Storefront-builder business logic: builder pages (section trees keyed by slug),
 * the active theme (one row per tenant), custom store pages (HTML), and navigation
 * menus (link trees keyed by handle). Builder pages and navigation menus are
 * upserted by their natural key.
 */
@Service
public class BuilderService {

    private final BuilderPageRepository builderPages;
    private final StorePageRepository storePages;
    private final ThemeSettingsRepository themes;
    private final NavigationMenuRepository navigationMenus;
    private final BuilderMapper mapper;

    public BuilderService(BuilderPageRepository builderPages, StorePageRepository storePages,
                          ThemeSettingsRepository themes, NavigationMenuRepository navigationMenus,
                          BuilderMapper mapper) {
        this.builderPages = builderPages;
        this.storePages = storePages;
        this.themes = themes;
        this.navigationMenus = navigationMenus;
        this.mapper = mapper;
    }

    // ---- builder pages -------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ListBuilderPages200ResponseDataInner> listBuilderPages() {
        return builderPages.findAll(Sort.by(Sort.Direction.ASC, "slug")).stream()
                .map(mapper::toBuilderPageSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public BuilderPage getBuilderPage(String slug) {
        return mapper.toBuilderPage(requireBuilderPage(slug));
    }

    /** Upserts the builder page at {@code slug} (creates it if absent). */
    @Transactional
    public BuilderPage saveBuilderPage(String slug, SaveBuilderPageRequest req) {
        BuilderPageEntity page = builderPages.findBySlug(slug).orElseGet(() -> {
            BuilderPageEntity created = new BuilderPageEntity();
            created.setSlug(slug);
            return created;
        });
        page.setTitle(req.getTitle());
        page.setSections(mapper.fromSections(req.getSections()));
        boolean publish = Boolean.TRUE.equals(req.getIsPublished());
        page.setPublished(publish);
        if (publish && page.getPublishedAt() == null) {
            page.setPublishedAt(OffsetDateTime.now());
        }
        builderPages.saveAndFlush(page);
        return mapper.toBuilderPage(page);
    }

    // ---- theme ---------------------------------------------------------------

    @Transactional
    public ThemeSettings getTheme() {
        return mapper.toTheme(getOrCreateTheme());
    }

    @Transactional
    public ThemeSettings updateTheme(UpdateThemeRequest req) {
        ThemeSettingsEntity theme = getOrCreateTheme();
        mapper.applyTheme(theme, req);
        return mapper.toTheme(theme);
    }

    // ---- store pages ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<StorePage> listStorePages() {
        return storePages.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(mapper::toStorePage)
                .toList();
    }

    @Transactional(readOnly = true)
    public StorePage getStorePage(UUID id) {
        return mapper.toStorePage(requireStorePage(id));
    }

    @Transactional
    public StorePage createStorePage(CreatePageRequest req) {
        if (storePages.existsBySlug(req.getSlug())) {
            throw BusinessException.conflict("SLUG_TAKEN", "Page slug already in use: " + req.getSlug());
        }
        StorePageEntity page = new StorePageEntity();
        page.setTitle(req.getTitle());
        page.setSlug(req.getSlug());
        page.setBodyHtml(req.getBodyHtml());
        page.setSeoTitle(req.getSeoTitle());
        page.setSeoDescription(req.getSeoDescription());
        page.setPublished(Boolean.TRUE.equals(req.getIsPublished()));
        storePages.saveAndFlush(page);
        return mapper.toStorePage(page);
    }

    @Transactional
    public StorePage updateStorePage(UUID id, UpdatePageRequest req) {
        StorePageEntity page = requireStorePage(id);
        if (req.getSlug() != null && !req.getSlug().equals(page.getSlug())) {
            if (storePages.existsBySlug(req.getSlug())) {
                throw BusinessException.conflict("SLUG_TAKEN", "Page slug already in use: " + req.getSlug());
            }
            page.setSlug(req.getSlug());
        }
        if (req.getTitle() != null) {
            page.setTitle(req.getTitle());
        }
        if (req.getBodyHtml() != null) {
            page.setBodyHtml(req.getBodyHtml());
        }
        if (req.getSeoTitle() != null) {
            page.setSeoTitle(req.getSeoTitle());
        }
        if (req.getSeoDescription() != null) {
            page.setSeoDescription(req.getSeoDescription());
        }
        if (req.getIsPublished() != null) {
            page.setPublished(req.getIsPublished());
        }
        return mapper.toStorePage(page);
    }

    @Transactional
    public void deleteStorePage(UUID id) {
        storePages.delete(requireStorePage(id));
    }

    // ---- navigation ----------------------------------------------------------

    @Transactional(readOnly = true)
    public List<GetNavigationMenus200ResponseDataInner> getNavigationMenus() {
        return navigationMenus.findAll(Sort.by(Sort.Direction.ASC, "handle")).stream()
                .map(mapper::toNavMenu)
                .toList();
    }

    /** Upserts the menu at {@code handle} (creates it if absent). */
    @Transactional
    public void updateNavigationMenu(String handle, UpdateNavigationRequest req) {
        NavigationMenuEntity menu = navigationMenus.findByHandle(handle).orElseGet(() -> {
            NavigationMenuEntity created = new NavigationMenuEntity();
            created.setHandle(handle);
            created.setTitle(handle);
            return created;
        });
        menu.setItems(mapper.fromNavItems(req.getItems()));
        navigationMenus.save(menu);
    }

    // ---- helpers -------------------------------------------------------------

    private BuilderPageEntity requireBuilderPage(String slug) {
        return builderPages.findBySlug(slug)
                .orElseThrow(() -> BusinessException.notFound("Builder page not found: " + slug));
    }

    private StorePageEntity requireStorePage(UUID id) {
        return storePages.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Store page not found: " + id));
    }

    private ThemeSettingsEntity getOrCreateTheme() {
        return themes.findFirstByOrderByCreatedAtAsc()
                .orElseGet(() -> themes.saveAndFlush(new ThemeSettingsEntity()));
    }
}
