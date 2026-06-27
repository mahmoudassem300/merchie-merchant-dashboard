-- Tenant-DB schema, module 4: Discounts (single discounts table).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.

CREATE TABLE IF NOT EXISTS discounts (
    id                UUID PRIMARY KEY,
    code              VARCHAR(255)     NOT NULL UNIQUE,
    type              VARCHAR(32)      NOT NULL,
    value             DOUBLE PRECISION NOT NULL,
    applies_to        VARCHAR(32)      NOT NULL DEFAULT 'all',
    target_ids        JSONB,
    min_order_amount  DOUBLE PRECISION,
    min_quantity      INTEGER,
    usage_limit       INTEGER,
    used_count        INTEGER          NOT NULL DEFAULT 0,
    once_per_customer BOOLEAN          NOT NULL DEFAULT FALSE,
    is_active         BOOLEAN          NOT NULL DEFAULT TRUE,
    starts_at         TIMESTAMPTZ,
    ends_at           TIMESTAMPTZ,
    created_at        TIMESTAMPTZ      NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ      NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_discounts_is_active ON discounts (is_active);
