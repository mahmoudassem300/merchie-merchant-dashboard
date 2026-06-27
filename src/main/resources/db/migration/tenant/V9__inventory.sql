-- Tenant-DB schema, module 9 (expansion Phase 10): Inventory.
-- Stock locations, per-variant levels, and an append-only adjustment ledger.
-- Backfills levels from the existing product_variants.inventory_quantity into a
-- seeded default location, so stock the catalog already records is not lost.
-- Column names are snake_case to match Hibernate's naming strategy.

CREATE TABLE IF NOT EXISTS inventory_locations (
    id          UUID PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    code        VARCHAR(64),
    address     TEXT,
    is_default  BOOLEAN NOT NULL DEFAULT FALSE,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS inventory_levels (
    id          UUID PRIMARY KEY,
    location_id UUID NOT NULL REFERENCES inventory_locations (id) ON DELETE CASCADE,
    variant_id  UUID NOT NULL REFERENCES product_variants (id) ON DELETE CASCADE,
    available   INTEGER NOT NULL DEFAULT 0,
    reserved    INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (location_id, variant_id)
);
CREATE INDEX IF NOT EXISTS idx_inventory_levels_variant ON inventory_levels (variant_id);
CREATE INDEX IF NOT EXISTS idx_inventory_levels_location ON inventory_levels (location_id);

CREATE TABLE IF NOT EXISTS inventory_adjustments (
    id                  UUID PRIMARY KEY,
    location_id         UUID NOT NULL REFERENCES inventory_locations (id),
    variant_id          UUID NOT NULL,
    delta               INTEGER NOT NULL,
    mode                VARCHAR(16) NOT NULL,
    reason              VARCHAR(32) NOT NULL,
    note                VARCHAR(500),
    resulting_available INTEGER NOT NULL,
    created_by          VARCHAR(255),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_inventory_adjustments_variant ON inventory_adjustments (variant_id);
CREATE INDEX IF NOT EXISTS idx_inventory_adjustments_location ON inventory_adjustments (location_id);

-- Seed a default location (only if none exists yet).
INSERT INTO inventory_locations (id, name, code, is_default, is_active)
SELECT gen_random_uuid(), 'Default', 'DEFAULT', TRUE, TRUE
WHERE NOT EXISTS (SELECT 1 FROM inventory_locations);

-- Backfill one level per existing variant at the default location.
INSERT INTO inventory_levels (id, location_id, variant_id, available, reserved)
SELECT gen_random_uuid(), loc.id, v.id, v.inventory_quantity, 0
FROM product_variants v
CROSS JOIN (SELECT id FROM inventory_locations WHERE is_default = TRUE ORDER BY created_at LIMIT 1) loc
WHERE NOT EXISTS (
    SELECT 1 FROM inventory_levels l WHERE l.variant_id = v.id AND l.location_id = loc.id
);
