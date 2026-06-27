-- Tenant-DB schema, module 5: Orders (orders + line items + timeline + fulfillments).
-- Applied by TenantDataSourceProvider's Flyway run on each tenant DB.
-- Column names are snake_case to match Hibernate's CamelCaseToUnderscoresNamingStrategy.
-- No create endpoint exists yet (orders originate from the storefront checkout, which
-- is out of scope for the dashboard) — these tables are read/managed, not inserted here.

CREATE TABLE IF NOT EXISTS orders (
    id                 UUID PRIMARY KEY,
    order_number       INTEGER,
    email              VARCHAR(320),
    status             VARCHAR(32)      NOT NULL DEFAULT 'open',
    financial_status   VARCHAR(32)      NOT NULL DEFAULT 'pending',
    fulfillment_status VARCHAR(32)      NOT NULL DEFAULT 'unfulfilled',
    currency           VARCHAR(8)       NOT NULL DEFAULT 'USD',
    total              DOUBLE PRECISION NOT NULL DEFAULT 0,
    subtotal           DOUBLE PRECISION NOT NULL DEFAULT 0,
    discount_amount    DOUBLE PRECISION,
    shipping_amount    DOUBLE PRECISION,
    tax_amount         DOUBLE PRECISION,
    phone              VARCHAR(64),
    customer_id        UUID,
    customer_name      VARCHAR(511),
    shipping_address   JSONB,
    billing_address    JSONB,
    payment_method     VARCHAR(64),
    payment_reference  VARCHAR(255),
    discount_code      VARCHAR(255),
    notes              TEXT,
    customer_notes     TEXT,
    cancel_reason      VARCHAR(64),
    cancelled_at       TIMESTAMPTZ,
    created_at         TIMESTAMPTZ      NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ      NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders (status);
CREATE INDEX IF NOT EXISTS idx_orders_financial_status ON orders (financial_status);
CREATE INDEX IF NOT EXISTS idx_orders_fulfillment_status ON orders (fulfillment_status);
CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders (customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders (created_at);

CREATE TABLE IF NOT EXISTS order_line_items (
    id              UUID PRIMARY KEY,
    order_id        UUID NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id      UUID,
    variant_id      UUID,
    title           VARCHAR(500),
    variant_title   VARCHAR(255),
    sku             VARCHAR(255),
    quantity        INTEGER          NOT NULL DEFAULT 1,
    price           DOUBLE PRECISION NOT NULL DEFAULT 0,
    discount_amount DOUBLE PRECISION,
    total           DOUBLE PRECISION NOT NULL DEFAULT 0,
    image_url       TEXT,
    position        INTEGER          NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_order_line_items_order ON order_line_items (order_id);

CREATE TABLE IF NOT EXISTS order_timeline (
    id                     UUID PRIMARY KEY,
    order_id               UUID NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    message                TEXT NOT NULL,
    type                   VARCHAR(32),
    is_visible_to_customer BOOLEAN NOT NULL DEFAULT FALSE,
    created_by             VARCHAR(255),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_order_timeline_order ON order_timeline (order_id);

CREATE TABLE IF NOT EXISTS fulfillments (
    id               UUID PRIMARY KEY,
    order_id         UUID NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    status           VARCHAR(32),
    tracking_number  VARCHAR(255),
    tracking_company VARCHAR(255),
    tracking_url     TEXT,
    shipped_at       TIMESTAMPTZ,
    position         INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_fulfillments_order ON fulfillments (order_id);
