-- Tenant-DB schema, module 1: Products (products + variants + images + options).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB's first connect.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.

CREATE TABLE IF NOT EXISTS products (
    id              UUID PRIMARY KEY,
    title           VARCHAR(500) NOT NULL,
    slug            VARCHAR(255) NOT NULL UNIQUE,
    description     TEXT,
    vendor          VARCHAR(255),
    product_type    VARCHAR(255),
    status          VARCHAR(32)  NOT NULL DEFAULT 'draft',
    seo_title       VARCHAR(255),
    seo_description  VARCHAR(500),
    published_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_products_status ON products (status);

CREATE TABLE IF NOT EXISTS product_tags (
    product_id UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    tag        VARCHAR(255)
);
CREATE INDEX IF NOT EXISTS idx_product_tags_product ON product_tags (product_id);

CREATE TABLE IF NOT EXISTS product_options (
    id         UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    name       VARCHAR(255) NOT NULL,
    position   INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_product_options_product ON product_options (product_id);

CREATE TABLE IF NOT EXISTS product_option_values (
    option_id      UUID NOT NULL REFERENCES product_options (id) ON DELETE CASCADE,
    value          VARCHAR(255),
    value_position INTEGER
);
CREATE INDEX IF NOT EXISTS idx_product_option_values_option ON product_option_values (option_id);

CREATE TABLE IF NOT EXISTS product_variants (
    id                  UUID PRIMARY KEY,
    product_id          UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    title               VARCHAR(255),
    price               DOUBLE PRECISION NOT NULL,
    compare_at_price    DOUBLE PRECISION,
    cost                DOUBLE PRECISION,
    sku                 VARCHAR(255),
    barcode             VARCHAR(255),
    track_inventory     BOOLEAN NOT NULL DEFAULT FALSE,
    inventory_quantity  INTEGER NOT NULL DEFAULT 0,
    low_stock_threshold INTEGER,
    weight              DOUBLE PRECISION,
    weight_unit         VARCHAR(8),
    option1             VARCHAR(255),
    option2             VARCHAR(255),
    option3             VARCHAR(255),
    position            INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_product_variants_product ON product_variants (product_id);

CREATE TABLE IF NOT EXISTS product_images (
    id         UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    url        TEXT NOT NULL,
    alt        VARCHAR(500),
    position   INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_product_images_product ON product_images (product_id);
