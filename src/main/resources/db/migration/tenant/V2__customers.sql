-- Tenant-DB schema, module 2: Customers (customers + tags + addresses).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.

CREATE TABLE IF NOT EXISTS customers (
    id                UUID PRIMARY KEY,
    email             VARCHAR(320),
    phone             VARCHAR(64),
    first_name        VARCHAR(255),
    last_name         VARCHAR(255),
    accepts_marketing BOOLEAN          NOT NULL DEFAULT FALSE,
    total_orders      INTEGER          NOT NULL DEFAULT 0,
    total_spent       DOUBLE PRECISION NOT NULL DEFAULT 0,
    notes             TEXT,
    created_at        TIMESTAMPTZ      NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ      NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_customers_email ON customers (email);
CREATE INDEX IF NOT EXISTS idx_customers_total_spent ON customers (total_spent);

CREATE TABLE IF NOT EXISTS customer_tags (
    customer_id UUID NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    tag         VARCHAR(255)
);
CREATE INDEX IF NOT EXISTS idx_customer_tags_customer ON customer_tags (customer_id);

CREATE TABLE IF NOT EXISTS customer_addresses (
    id           UUID PRIMARY KEY,
    customer_id  UUID NOT NULL REFERENCES customers (id) ON DELETE CASCADE,
    first_name   VARCHAR(255),
    last_name    VARCHAR(255),
    address1     VARCHAR(500),
    address2     VARCHAR(500),
    city         VARCHAR(255),
    country      VARCHAR(255),
    country_code VARCHAR(2),
    postal_code  VARCHAR(32),
    phone        VARCHAR(64),
    position     INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_customer_addresses_customer ON customer_addresses (customer_id);
