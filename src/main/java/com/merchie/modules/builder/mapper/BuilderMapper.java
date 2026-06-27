package com.merchie.modules.builder.mapper;

import com.merchie.api.model.BuilderPage;
import com.merchie.api.model.BuilderSection;
import com.merchie.api.model.GetNavigationMenus200ResponseDataInner;
import com.merchie.api.model.ListBuilderPages200ResponseDataInner;
import com.merchie.api.model.NavigationMenuItem;
import com.merchie.api.model.StorePage;
import com.merchie.api.model.ThemeSettings;
import com.merchie.api.model.UpdateThemeRequest;
import com.merchie.modules.builder.entity.BuilderPageEntity;
import com.merchie.modules.builder.entity.NavigationMenuEntity;
import com.merchie.modules.builder.entity.StorePageEntity;
import com.merchie.modules.builder.entity.ThemeSettingsEntity;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Converts builder entities to the generated API models. The free-form
 * section/menu trees are stored as jsonb {@code List<Map>} and converted to/from the
 * typed models here (via Jackson), keeping the entities decoupled from the
 * generated DTOs.
 */
@Component
public class BuilderMapper {

    private final ObjectMapper objectMapper;

    public BuilderMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // ---- builder pages -------------------------------------------------------

    public BuilderPage toBuilderPage(BuilderPageEntity p) {
        return new BuilderPage()
                .id(p.getId())
                .slug(p.getSlug())
                .title(p.getTitle())
                .sections(toSections(p.getSections()))
                .isPublished(p.isPublished())
                .publishedAt(p.getPublishedAt())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt());
    }

    public ListBuilderPages200ResponseDataInner toBuilderPageSummary(BuilderPageEntity p) {
        return new ListBuilderPages200ResponseDataInner()
                .id(p.getId())
                .slug(p.getSlug())
                .title(p.getTitle())
                .isPublished(p.isPublished())
                .updatedAt(p.getUpdatedAt());
    }

    public List<BuilderSection> toSections(List<Map<String, Object>> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(objectMapper.convertValue(raw, BuilderSection[].class));
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fromSections(List<BuilderSection> sections) {
        return sections != null ? objectMapper.convertValue(sections, List.class) : null;
    }

    // ---- store pages ---------------------------------------------------------

    public StorePage toStorePage(StorePageEntity p) {
        return new StorePage()
                .id(p.getId())
                .title(p.getTitle())
                .slug(p.getSlug())
                .bodyHtml(p.getBodyHtml())
                .seoTitle(p.getSeoTitle())
                .seoDescription(p.getSeoDescription())
                .isPublished(p.isPublished())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt());
    }

    // ---- theme ---------------------------------------------------------------

    public ThemeSettings toTheme(ThemeSettingsEntity t) {
        return new ThemeSettings()
                .templateId(t.getTemplateId())
                .primaryColor(t.getPrimaryColor())
                .secondaryColor(t.getSecondaryColor())
                .backgroundColor(t.getBackgroundColor())
                .textColor(t.getTextColor())
                .fontFamily(t.getFontFamily() != null
                        ? ThemeSettings.FontFamilyEnum.fromValue(t.getFontFamily()) : null)
                .borderRadiusStyle(t.getBorderRadiusStyle() != null
                        ? ThemeSettings.BorderRadiusStyleEnum.fromValue(t.getBorderRadiusStyle()) : null);
    }

    public void applyTheme(ThemeSettingsEntity t, UpdateThemeRequest req) {
        if (req.getTemplateId() != null) {
            t.setTemplateId(req.getTemplateId());
        }
        ThemeSettings s = req.getSettings();
        if (s != null) {
            if (s.getTemplateId() != null) {
                t.setTemplateId(s.getTemplateId());
            }
            if (s.getPrimaryColor() != null) {
                t.setPrimaryColor(s.getPrimaryColor());
            }
            if (s.getSecondaryColor() != null) {
                t.setSecondaryColor(s.getSecondaryColor());
            }
            if (s.getBackgroundColor() != null) {
                t.setBackgroundColor(s.getBackgroundColor());
            }
            if (s.getTextColor() != null) {
                t.setTextColor(s.getTextColor());
            }
            if (s.getFontFamily() != null) {
                t.setFontFamily(s.getFontFamily().getValue());
            }
            if (s.getBorderRadiusStyle() != null) {
                t.setBorderRadiusStyle(s.getBorderRadiusStyle().getValue());
            }
        }
    }

    // ---- navigation ----------------------------------------------------------

    public GetNavigationMenus200ResponseDataInner toNavMenu(NavigationMenuEntity m) {
        return new GetNavigationMenus200ResponseDataInner()
                .id(m.getId())
                .title(m.getTitle())
                .handle(m.getHandle())
                .items(toNavItems(m.getItems()));
    }

    public List<NavigationMenuItem> toNavItems(List<Map<String, Object>> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(objectMapper.convertValue(raw, NavigationMenuItem[].class));
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fromNavItems(List<NavigationMenuItem> items) {
        return items != null ? objectMapper.convertValue(items, List.class) : null;
    }
}
