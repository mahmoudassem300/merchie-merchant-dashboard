-- Tenant-DB schema, module 3: Collections (collections + collection_products join).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.

CREATE TABLE IF NOT EXISTS collections (
    id           UUID PRIMARY KEY,
    title        VARCHAR(500) NOT NULL,
    slug         VARCHAR(255) NOT NULL UNIQUE,
    description  TEXT,
    type         VARCHAR(32)  NOT NULL DEFAULT 'manual',
    image_url    TEXT,
    rules        JSONB,
    is_published BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_collections_type ON collections (type);

-- Explicit membership for manual collections. product_id is a soft reference into
-- products (no FK: a collection may outlive a hard-deleted product; the service
-- resolves live products on read). Unique per (collection, product).
CREATE TABLE IF NOT EXISTS collection_products (
    id            UUID PRIMARY KEY,
    collection_id UUID NOT NULL REFERENCES collections (id) ON DELETE CASCADE,
    product_id    UUID NOT NULL,
    position      INTEGER NOT NULL DEFAULT 0,
    UNIQUE (collection_id, product_id)
);
CREATE INDEX IF NOT EXISTS idx_collection_products_collection ON collection_products (collection_id);
CREATE INDEX IF NOT EXISTS idx_collection_products_product ON collection_products (product_id);
