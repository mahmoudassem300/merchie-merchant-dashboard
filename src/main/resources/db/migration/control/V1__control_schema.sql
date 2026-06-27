-- Control-plane schema (admin-owned `merchie_control` database).
-- Holds merchant login accounts, the per-tenant datasource registry, and the
-- session token tables this dashboard reads/writes via JdbcTemplate.
--
-- In production the separate admin project owns this schema; the merchant
-- dashboard only applies it locally (dev profile, ControlSchemaInitializer).

CREATE TABLE IF NOT EXISTS tenant_datasources (
    tenant_id       UUID         PRIMARY KEY,
    store_slug      VARCHAR(120) NOT NULL UNIQUE,
    store_name      VARCHAR(255) NOT NULL,
    status          VARCHAR(32)  NOT NULL DEFAULT 'active',
    db_host         VARCHAR(255) NOT NULL,
    db_port         INTEGER      NOT NULL DEFAULT 5432,
    db_name         VARCHAR(120) NOT NULL,
    db_username     VARCHAR(120) NOT NULL,
    db_password_enc TEXT         NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS merchant_accounts (
    id            UUID         PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255),
    role          VARCHAR(32)  NOT NULL DEFAULT 'OWNER',
    store_slug    VARCHAR(120) NOT NULL,
    tenant_id     UUID         NOT NULL REFERENCES tenant_datasources (tenant_id),
    status        VARCHAR(32)  NOT NULL DEFAULT 'active',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_merchant_email_store UNIQUE (email, store_slug)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    token      VARCHAR(255) PRIMARY KEY,
    account_id UUID         NOT NULL REFERENCES merchant_accounts (id),
    tenant_id  UUID         NOT NULL,
    store_slug VARCHAR(120) NOT NULL,
    expires_at TIMESTAMPTZ  NOT NULL,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_account ON refresh_tokens (account_id);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    token      VARCHAR(255) PRIMARY KEY,
    account_id UUID         NOT NULL REFERENCES merchant_accounts (id),
    expires_at TIMESTAMPTZ  NOT NULL,
    used       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_password_reset_tokens_account ON password_reset_tokens (account_id);
