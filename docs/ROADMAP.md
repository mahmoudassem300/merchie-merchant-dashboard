# Implementation Roadmap — Merchant Modules Checklist

> Durable, version-controlled copy of the build plan. **Static reference** for *what*
> to build and *in what order*. Live status (last done / next step / change log) is in
> [`PROGRESS.md`](PROGRESS.md); per-feature entity/repo detail is in [`PLAN-02.md`](PLAN-02.md).
> Conventions and the per-module recipe are in [`../CLAUDE.md`](../CLAUDE.md).

## Decisions
- **Build order = dependency order** (catalog → customers → grouping → orders →
  presentation/config → analytics last).
- **Scope = MVP per module, stub infra-dependent endpoints to `501`**, then build the
  shared infra service just-in-time and retrofit the stubbed endpoints.

Every module follows the same layering (`CLAUDE.md §9`):
`db/migration/tenant/V00X__*.sql` → `entity/` → `repository/` → `mapper/` →
`service/` (`@Transactional`) → `web/XxxApiDelegateImpl`. All tenant feature code lives
under `com.merchie.modules.<feature>` and persists to the **tenant DB** (never control).

---

## Phase 0 — Prerequisites  ✅ done
- [x] Create `src/main/resources/db/migration/tenant/` (Flyway tenant location).
- [x] Demo tenant DB credentials seeded from local Postgres creds (`ControlSchemaInitializer`).
- [x] `merchant_demo` DB exists; tenant Flyway runs on first connect.
- [x] Hibernate `CamelCaseToUnderscoresNamingStrategy` set on the tenant EMF.

## Phase 1 — Products  ⏳ in progress (MVP code done; final runtime re-verify pending)
Contract: `merchant-products.yaml`. Tables: `products`, `product_variants`,
`product_images`, `product_options` (+ `product_tags`, `product_option_values`).
- [x] `V1__products.sql`, entities, repositories, mapper, `ProductService`, delegate.
- [x] MVP endpoints: list (filter/sort/paginate), create (+nested options/variants),
      get detail, patch, delete (archive), bulk, add/update/delete variant.
- [x] Stubbed → 501: image upload/delete/reorder, ai/description, import, export.
- [ ] Final re-verify (enum query-param converter + variant-flush fixes applied; retest).

## Phase 2 — Customers  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-customers.yaml`. Tables: `customers`, `customer_addresses`.
- [x] Schema + layers. MVP: list (search/minSpent/maxSpent), get detail (addresses), patch.
- [x] `GET /{id}/orders` returns empty page until Orders lands, then wire it.
- [x] Stub → 501: export (CSV).

## Phase 3 — Collections  *(depends on Products)*  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-collections.yaml`. Tables: `collections`, `collection_products`.
- [x] Schema + layers. All endpoints MVP: list, create, get (with products), patch,
      delete, add products, remove product, reorder.
- [x] Enriched the contract with typed response schemas; wired the deferred
      `collectionId` filter in `ProductService.list`.

## Phase 4 — Discounts  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-discounts.yaml`. Table: `discounts`.
- [x] Schema + layers. All MVP: list, create, get (usage), patch, deactivate,
      `generate` (bulk unique-code generation).

## Phase 5 — Orders  *(heaviest; depends on Products + Customers)*  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-orders.yaml`. Tables: `orders`, `order_line_items`,
`order_timeline`, `fulfillments`.
- [x] Schema + layers. MVP: list (status/financial/fulfillment/date filters), get detail,
      fulfill, refund, cancel, add note (`notifyCustomer` no-op until Email).
- [x] Stub → 501: resend-confirmation (Email), export (CSV).
- [x] Wire Customers `GET /{id}/orders` to real order data.

## Phase 6 — Infra: StorageService + Media + Settings  ✅ done (MVP code; runtime re-verify pending)
- [x] `storage/StorageService` (`LocalStorageService` + static serving; S3/CDN swap-in for prod).
- [x] Media module (`media_assets`): upload/list/patch/delete via StorageService.
- [x] Retrofit Products image endpoints (Phase 1 stubs) to StorageService.
- [x] Settings module (`store_settings`; shipping/tax jsonb): general/shipping/tax + logo upload.

## Phase 7 — Builder  *(standalone; JSON blobs)*  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-builder.yaml`. Tables: `builder_pages`, `store_pages`,
`theme_settings`, `navigation_menus`.
- [x] Schema + layers. All MVP: builder pages list/get/save, theme get/put, store pages
      CRUD, navigation get/put.

## Phase 8 — Infra: EmailService + AiContentService + CSV  *(retrofit stubs)*  ✅ done (dev impls; runtime re-verify pending)
- [x] `email/EmailService` (`LoggingEmailService`) → Orders notify/resend + Auth forgot/reset.
- [x] `content/AiContentService` (`TemplateAiContentService`; Claude-backed impl is the prod target) → Products ai/description.
- [x] CSV services (`csv/{CsvWriter,CsvReader,CsvSupport}`) → Products import + Products/Orders/Customers export.

## Phase 9 — Analytics (Dashboard)  *(last; read-only over everything)*  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-analytics.yaml`. No table/migration — aggregation only.
- [x] `MerchantAnalyticsService` + delegate: overview KPIs, revenue chart, top-products,
      recent-orders.
- [x] Narrow read-only `Repository` projections over Orders/Products (JPQL aggregates),
      reusing `CustomerRepository` for customer counts and `OrderService` for recent orders.

---

## Expansion roadmap (post-MVP — completeness + MENA/AI differentiators)

> The MVP (Phases 0–9) reaches Shopify-style parity. These phases deepen where global
> platforms are weak and where the Egypt/MENA market (note `revenueEgp`) actually hurts.
> **Build order picked with the user:** Inventory → COD Intelligence → WhatsApp Commerce.
> Each still follows the standard module recipe (`CLAUDE.md §9`).

### Phase 10 — Inventory  *(foundational; pure tenant DB, no external deps)*  ✅ done (MVP code; runtime re-verify pending)
Contract: `merchant-inventory.yaml`. Tables: `inventory_locations`, `inventory_levels`
(per location+variant), `inventory_adjustments` (append-only ledger).
- [x] `V9__inventory.sql` (+ default location + backfill `inventory_levels` from
      `product_variants.inventory_quantity`), entities, repositories, mapper, service, delegate.
- [x] Endpoints: locations CRUD; `GET /inventory/levels` (filters: locationId, lowStock,
      search); `POST /inventory/adjustments` (mode set/add/remove + reason + note);
      `GET /inventory/adjustments` (history).
- [x] **Wired**: `ProductVariantEntity.inventoryQuantity` kept as the denormalized total
      (sum of available across locations), maintained by the service → Products list/detail
      and Analytics `outOfStock` stay correct. Orders **restock on refund/cancel** wired via
      the `RefundOrderRequest`/`CancelOrderRequest` `restock` flags (previously a no-op).
- [x] Resolves the carried-over "restock is a no-op until inventory write-back lands."

### Phase 11 — COD Intelligence  *(the unique MENA wedge)*  ⬜ planned
Contract: `merchant-cod.yaml`. Tables: `cod_verifications`, `order_risk_scores`,
`returner_blacklist`, `cod_remittances`. Infra: `OtpService`/`SmsService` (dev impl = log,
swappable like `EmailService`).
- [ ] OTP phone verification for COD orders (`send-otp` / `verify`).
- [ ] Order risk scoring (repeat-returner blacklist, fake-number/address signals).
- [ ] Courier COD reconciliation (collected vs. remitted).

### Phase 12 — WhatsApp Commerce  *(channel reach; heaviest external integration)*  ⬜ planned
Contract: `merchant-whatsapp.yaml`. Tables: `wa_templates`, `wa_messages`,
`wa_conversations`, `wa_broadcasts`. Infra: `WhatsAppService` (dev impl = log).
- [ ] Order-update + abandoned-cart messages, broadcasts, support inbox, inbound webhook.

### Further candidates (not yet scheduled)
Payments (gateways/transactions/payouts) · Shipping & Fulfillment (zones/rates/couriers:
Bosta/Mylerz/Aramex/R2S) · Returns/RMA · Staff & Roles (RBAC) + Audit log ·
Notifications hub (email/SMS/WhatsApp/push) · BNPL/installments (Valu/Sympl/aman/Contact) ·
Marketplace sync (Noon/Jumia/Amazon.eg) · ETA e-invoicing compliance · AI-native suite
(conversational analytics, support agent, demand forecasting/smart restock, AI merchandising)
· Loyalty & referrals · Marketing automation · Reviews & UGC.

---

## Dependency summary
```
Products ──┬─> Collections
           ├─> Discounts (loose)
           └─> Orders ──> Analytics
Customers ───────────────^   ^
StorageService ─> Media, Settings(logo), Products(images)
EmailService  ─> Orders(notify/resend), Auth(reset)
AI / CSV      ─> Products(ai/import/export), Orders/Customers(csv)
```

## Deferred-endpoint tracker (501 until its infra ships) — ✅ ALL CLEARED
| Endpoint(s) | Needs | Unblocked in | Status |
|---|---|---|---|
| Products images, Settings logo, Media | StorageService | Phase 6 | ✅ done |
| Orders notify/resend, Auth forgot/reset email | EmailService | Phase 8 | ✅ done |
| Products ai/description | AiContentService | Phase 8 | ✅ done |
| Products/Orders/Customers import/export | CSV services | Phase 8 | ✅ done |

No endpoints return 501 any more — the entire generated API surface is implemented.
Only **Phase 9 Analytics** remains on the roadmap.
