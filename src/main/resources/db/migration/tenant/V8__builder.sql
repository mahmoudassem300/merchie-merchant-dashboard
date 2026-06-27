-- Tenant-DB schema, module 8: Storefront Builder
-- (builder_pages + store_pages + theme_settings + navigation_menus).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- The section/menu trees are free-form jsonb owned by the storefront editor.

CREATE TABLE IF NOT EXISTS builder_pages (
    id           UUID PRIMARY KEY,
    slug         VARCHAR(255) NOT NULL UNIQUE,
    title        VARCHAR(255) NOT NULL,
    sections     JSONB,
    is_published BOOLEAN      NOT NULL DEFAULT FALSE,
    published_at TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS store_pages (
    id              UUID PRIMARY KEY,
    title           VARCHAR(255) NOT NULL,
    slug            VARCHAR(255) NOT NULL UNIQUE,
    body_html       TEXT,
    seo_title       VARCHAR(255),
    seo_description VARCHAR(500),
    is_published    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Single row per tenant (the active theme); created lazily on first read.
CREATE TABLE IF NOT EXISTS theme_settings (
    id                  UUID PRIMARY KEY,
    template_id         VARCHAR(255),
    primary_color       VARCHAR(16),
    secondary_color     VARCHAR(16),
    background_color    VARCHAR(16),
    text_color          VARCHAR(16),
    font_family         VARCHAR(64),
    border_radius_style VARCHAR(32),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS navigation_menus (
    id         UUID PRIMARY KEY,
    handle     VARCHAR(255) NOT NULL UNIQUE,
    title      VARCHAR(255),
    items      JSONB,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
