-- Tenant-DB schema, module 6: Media library (media_assets).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.

CREATE TABLE IF NOT EXISTS media_assets (
    id           UUID PRIMARY KEY,
    filename     VARCHAR(500),
    storage_key  TEXT,
    original_url TEXT,
    cdn_url      TEXT,
    variants     JSONB,
    size_bytes   BIGINT,
    mime_type    VARCHAR(255),
    alt          VARCHAR(500),
    folder       VARCHAR(255) NOT NULL DEFAULT 'general',
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_media_assets_folder ON media_assets (folder);
CREATE INDEX IF NOT EXISTS idx_media_assets_mime ON media_assets (mime_type);
