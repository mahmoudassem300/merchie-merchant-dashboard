-- Tenant-DB schema, module 7: Store settings (single-row store_settings).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Exactly one row per tenant DB (the store's own settings); created lazily on first read.

CREATE TABLE IF NOT EXISTS store_settings (
    id                UUID PRIMARY KEY,
    name              VARCHAR(255),
    tagline           VARCHAR(500),
    contact_email     VARCHAR(320),
    contact_phone     VARCHAR(64),
    logo_url          TEXT,
    favicon_url       TEXT,
    currency          VARCHAR(10)  NOT NULL DEFAULT 'USD',
    language          VARCHAR(10)  NOT NULL DEFAULT 'en',
    timezone          VARCHAR(100) NOT NULL DEFAULT 'UTC',
    address           JSONB,
    shipping_settings JSONB,
    tax_settings      JSONB,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now()
);
