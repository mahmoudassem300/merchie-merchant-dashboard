package com.merchie.modules.builder.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * The store's active theme (table {@code theme_settings}). One row per tenant DB,
 * created lazily on first read. Enum-valued fields ({@code fontFamily},
 * {@code borderRadiusStyle}) are stored as their string values.
 */
@Entity
@Table(name = "theme_settings")
public class ThemeSettingsEntity {

    @Id
    @UuidGenerator
    private UUID id;

    private String templateId;

    private String primaryColor;

    private String secondaryColor;

    private String backgroundColor;

    private String textColor;

    private String fontFamily;

    private String borderRadiusStyle;

    @CreationTimestamp
    @Column(updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    private OffsetDateTime updatedAt;

    public UUID getId() {
        return id;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public String getSecondaryColor() {
        return secondaryColor;
    }

    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public String getBorderRadiusStyle() {
        return borderRadiusStyle;
    }

    public void setBorderRadiusStyle(String borderRadiusStyle) {
        this.borderRadiusStyle = borderRadiusStyle;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
