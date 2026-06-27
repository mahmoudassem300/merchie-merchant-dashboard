# PROGRESS — Implementation Continuation Log

> **Purpose:** the single rolling source of truth for *what's done* and *what's
> next*, so any session can pick up exactly where the last one stopped.
>
> **Update protocol (do this at the end of every task):**
> 1. Append an entry to [§4 Change log](#4-change-log) (newest first): date, what
>    was implemented, how it was verified (or explicitly "not verified").
> 2. Refresh [§1 Current state](#1-current-state) — last completed + the next
>    concrete step.
> 3. Tick/append items in [§3 Backlog](#3-backlog).
> 4. Keep it honest: record what was NOT done or NOT tested.
>
> The full module checklist (all phases, dependency graph, deferred-endpoint
> tracker) lives in [`ROADMAP.md`](ROADMAP.md). Architecture, conventions, and the
> run recipe live in `CLAUDE.md`. Per-feature service/repository breakdown lives in
> `docs/PLAN-02.md`.

---

## 1. Current state

- **Last completed:** **Phase 10 — Inventory** (first **expansion-roadmap** module;
  MVP code). Added `com.merchie.modules.inventory` (`V9__inventory.sql`):
  `inventory_locations`, `inventory_levels` (per location+variant), `inventory_adjustments`
  (append-only ledger). Endpoints: locations CRUD, `GET /inventory/levels`
  (locationId/lowStock/search), `POST /inventory/adjustments` (set/add/remove + reason +
  note), `GET /inventory/adjustments` (history). The service routes every change through
  one `applyAbsolute` choke point that writes the ledger and syncs
  `ProductVariantEntity.inventoryQuantity` (the denormalized total). **Wired Orders
  restock on refund/cancel** (the previously no-op `restock` flag) → `InventoryService`.
  `V9` backfills levels from existing variant quantities into a seeded default location.
  MVP roadmap (Phases 0–9) was completed in the prior session. See log §4.
- **Build state:** `test-compile` clean on JDK 25 (verified 2026-06-23, exit 0; all nine
  inventory classes + the modified `OrderService` compiled).
- **Not verified (runtime):** **no** module has been runtime-tested against the
  `demo` tenant DB. New unexercised paths this phase: the `V9` migration + variant
  backfill, the level-spec joins (lowStock/search over variant+product), the
  adjust/restock flow + variant-total resync, and the Orders→Inventory restock wiring.
- **NEXT STEP →** Either continue the expansion roadmap (**Phase 11 — COD Intelligence**,
  see [`ROADMAP.md`](ROADMAP.md)) or runtime-smoke-test the full surface incl. Inventory
  against the `demo` tenant (§2b).

## 2. Next step (detailed)

**(a) Phase 11 — COD Intelligence (next expansion candidate).** The unique MENA wedge:
OTP phone verification for COD orders, order risk scoring (repeat-returner blacklist,
fake-number/address signals), and courier COD reconciliation. Needs a new
`OtpService`/`SmsService` infra (dev impl = log, swappable like `EmailService`). Contract:
new `merchant-cod.yaml`. Full plan: ROADMAP "Expansion roadmap → Phase 11".

**(b) Runtime-verify the slices.** Auth was proven live; the tenant query path
(lazy Hikari pool + first-connect Flyway against `merchant_demo`) has only been
compiled, not exercised. Run the dev profile and smoke-test each module. Notes:
for **Orders** there is **no create endpoint** (orders come from the storefront
checkout) — seed a row directly into `merchant_demo` to exercise
list/get/fulfill/refund/cancel/note/resend/export. For **Media / Products images /
Settings logo**, verify the uploaded file lands under `storage.local.base-dir` and
the returned `http://localhost:8080/uploads/...` URL serves (GET is permitted
without a token). For **Builder**, save a page / put a theme / put a nav menu and
confirm the jsonb trees round-trip. For **CSV**, export each entity and import a
small products CSV (`title[,description,vendor,productType,status,price]`). Email
flows log to the console (`LoggingEmailService`). For **Analytics**, with a couple
of seeded orders hit `/merchant/analytics/{overview,revenue,top-products,recent-orders}`
and confirm the KPIs, the zero-filled buckets, and the top-products join. For
**Inventory**, confirm `V9` seeds a default location + backfills `inventory_levels`
from existing variants; then `GET /inventory/levels` (try `lowStock=true`/`search`),
`POST /inventory/adjustments` (set/add/remove — check the variant's `inventoryQuantity`
total and the ledger update), `GET /inventory/adjustments`, and a refund/cancel with
`restock:true` (confirm stock returns + a `return` ledger row). Pre-reqs:
`createdb merchant_demo`; boot with `CONTROL_DB_PASS=123`. Tenant Flyway applies
`V1`–`V9` on first connect.

**Then:** the only remaining backlog item is non-live tests (§3.7) — e.g. a
profile/Testcontainers setup so `contextLoads` no longer needs a live `merchie_control`.

**Carried-over items (deliberate scope cuts, not stubs):**
- Money fields are `DOUBLE PRECISION`/`Double`, not `BigDecimal` — fine for the
  MVP; revisit if exact money math matters.
- Collections `rules` are stored/echoed but **not evaluated**; Orders `restock` is
  a **no-op** until inventory write-back lands; `orderNumber` has no generator.
- Media `variants` (thumbnails) are not generated — the map is empty for now.
- Infra dev impls: email **logs** (no SMTP), AI description is a **deterministic
  template** (not a real model call), product import runs **synchronously** but
  returns a synthetic `jobId` (no background job runner).

## 3. Backlog (ordered)

1. ✅ JwtService + Auth + SecurityConfig (auth slice).
2. ✅ **Products** (reference tenant slice) + `db/migration/tenant` bootstrap
   — compiled; ⬜ still needs a live tenant-DB smoke test (§2a).
3. ✅ **Customers** (Phase 2) + ✅ **Collections** (Phase 3, incl. `collectionId`
   product filter) + ✅ **Discounts** (Phase 4) + ✅ **Orders** (Phase 5, incl.
   Customers `GET /{id}/orders` wired) — all compiled; ⬜ still need a live
   tenant-DB smoke test (§2a). All five tenant feature modules now implemented.
4. ✅ Media (+ `StorageService`) + ✅ Settings (Phase 6) + ✅ Builder (Phase 7)
   — compiled; ⬜ live smoke test pending (§2a).
5. ✅ Analytics (Phase 9, read-only aggregation over the above) — compiled;
   ⬜ live smoke test pending (§2). **Final MVP roadmap item — Phases 0–9 done.**
6. ✅ Infra services (Phase 8): `EmailService` (Auth reset + Orders notify/resend),
   `AiContentService` (product descriptions), CSV import/export — all dev impls,
   compiled; ⬜ live smoke test pending (§2a). (`StorageService` ✅ done in Phase 6.)
7. ⬜ Tests that don't require a live control DB (e.g. profile/Testcontainers) —
   the current `contextLoads` eagerly needs `merchie_control`.
8. ⏳ **Expansion roadmap (post-MVP):** **Phase 10 — Inventory** (in progress) →
   Phase 11 COD Intelligence → Phase 12 WhatsApp Commerce → further candidates.
   See ROADMAP "Expansion roadmap".

## 4. Change log

### 2026-06-27 — Email-only login + CORS (frontend pre-wiring)
- **Motivation:** Angular merchant dashboard frontend requires (a) login with email + password only — no storeSlug — and (b) CORS headers so browser requests are not blocked.
- **Schema:** `V1__control_schema.sql` — `CONSTRAINT uq_merchant_email_store UNIQUE (email, store_slug)` → `CONSTRAINT uq_merchant_email UNIQUE (email)`. Enforces one-email-one-store so the backend can resolve the store from email alone. **Control DB must be dropped and recreated** (dev only; prod schema is owned by the admin project).
- **Contract:** `openapi/auth.yaml` — removed `storeSlug` from `MerchantLoginRequest` (required + property) and `ForgotPasswordRequest` (required + property). Response schemas unchanged (`MerchantProfile.storeSlug` still returned).
- **Repository:** `MerchantAccountRepository.findByEmailAndStoreSlug` → `findByEmail(email)` (single-arg, lower-case match).
- **Service:** `AuthService.login(email, password, storeSlug)` → `login(email, password)` — resolves storeSlug from the found account; `forgotPassword(email, storeSlug)` → `forgotPassword(email)`.
- **Delegate:** `AuthApiDelegateImpl` — dropped storeSlug args in `merchantLogin` and `forgotPassword`.
- **CORS:** `SecurityConfig` — added `corsConfigurationSource()` bean (localhost:4200 always allowed; prod origin via `APP_CORS_ORIGIN` env var / `app.cors.allowed-origin` in yaml); wired into the filter chain with `.cors(...)` before `.csrf(...)`. `application.yaml` — added `app.cors.allowed-origin` property.
- **Build:** `generate-sources` + `test-compile` clean on JDK 25 (exit 0).
- **Not verified (runtime):** the new login shape against a live control DB. Drop + recreate `merchie_control`, boot dev profile, smoke-test `POST /api/v1/auth/merchant/login` with `{"email":"owner@demo.test","password":"password123"}` (no storeSlug). Also smoke-test the CORS preflight (OPTIONS with Origin: http://localhost:4200).
- **NEXT STEP →** Start the Angular merchant dashboard frontend project.

### 2026-06-23 — Runtime smoke test of the 8 MVP feature modules + infra (dev profile)
- First **live** run of the tenant query path against `merchant_demo` (prior sessions
  were compile-only). Booted dev profile; tenant Flyway **V1–V8 applied** on first
  connect (24 tables). This clears the "⬜ live smoke test pending" caveat for
  Phases 1–8 in §2a/§3. (Analytics/Phase 9 and Inventory/Phase 10 were **not** in this
  run — Analytics untested; Inventory wasn't built into the running instance.)
- **Verified live:** Auth; Products (CRUD, nested options/variants, slug dedupe, bulk,
  variant update/delete); Customers (search + spend filters, address-derived summary);
  Collections (`rules` jsonb + `collectionId` filter); Discounts (create/list/get/
  deactivate/bulk-generate); Orders (fulfill/refund/cancel/note/resend, jsonb
  addresses, timeline, **3 emails dispatched**, Customers→Orders join); Media+Storage
  (upload → disk → public `/uploads` serve → list/filter/delete); Settings (general +
  tax/shipping jsonb + logo); Builder (pages/theme/store-pages/nav, nested jsonb);
  CSV export×3 + import; AI description en/ar (valid UTF-8). Full repros:
  `target/SMOKE-FINDINGS.md`.
- **Bugs found (NOT fixed — findings only):**
  - **BUG-1** `addVariant`/`addImage` return `id:null` (Spring Data `save`=merge on an
    already-persisted parent assigns the generated id to a managed copy; the row itself
    persists correctly). update/delete variant work with a real id.
  - **BUG-2/BUG-5** `updateDiscount`, `updateStorePage`, `updateProductVariant` `$ref`
    the `Create*Request` schema → partial PATCH → **422**, and a full-body PATCH
    **resets omitted fields to defaults** (verified discount `target_ids`→`[]`,
    `applies_to`→`all`). Need dedicated all-optional `UpdateXxxRequest` + skip-null apply.
  - **ISSUE-3** discount `targetIds` persisted but never returned (write-only / contract gap).
  - **ISSUE-4** `GlobalExceptionHandler` returns **500** for `NoResourceFoundException`
    (unknown route / missing `/uploads` file), `HttpRequestMethodNotSupportedException`,
    and `MethodArgumentTypeMismatchException` (non-UUID path param) — should be 404/405/400.
- **No app code changed this entry** — purely a verification pass.

### 2026-06-23 — Phase 10 (expansion): Inventory (compiled; first post-MVP module)
- **New direction:** with the MVP (Phases 0–9) done, started a post-MVP **expansion
  roadmap** (see ROADMAP "Expansion roadmap"): Inventory → COD Intelligence → WhatsApp
  Commerce → further candidates (chosen with the user). Documented first, then built Inventory.
- **Added `com.merchie.modules.inventory`** (`V9__inventory.sql`) — pure tenant-DB, no
  external deps:
  - `entity/`: `InventoryLocationEntity` (one flagged `isDefault`), `InventoryLevelEntity`
    (real `@ManyToOne` to `InventoryLocationEntity` + `ProductVariantEntity`, unique
    location+variant, `available`/`reserved`), `InventoryAdjustmentEntity` (append-only
    ledger; `variantId` a **soft** UUID ref so audit survives variant deletion).
  - `repository/`: `InventoryLocationRepository` (default/first finders),
    `InventoryLevelRepository` (`JpaSpecificationExecutor` + `findByLocationIdAndVariantId`,
    `sumAvailableByVariantId`, `onHandByLocation`), `InventoryAdjustmentRepository`
    (`JpaSpecificationExecutor` + `countByLocationId`).
  - `mapper/InventoryMapper`: level mapping navigates variant→product (inside the tx);
    adjustment mapping takes the resolved variant (nullable) for title/SKU.
  - `service/InventoryService`: locations CRUD (single-default invariant; delete guarded
    against default/stock/history), `listLevels` (spec joins variant+product for
    lowStock+search), `adjust` (set/add/remove; remove clamps at 0), `listAdjustments`
    (batch-resolves variant titles), and **`restock`** (the Orders hook). Every mutation
    goes through one `applyAbsolute` choke point → writes the ledger **and** resyncs
    `ProductVariantEntity.inventoryQuantity` (the denormalized total read by Products +
    Analytics out-of-stock). `createdBy` from `SecurityUtils.require()`.
  - `web/MerchantInventoryApiDelegateImpl`: thin mapping; 201 on create/adjust.
- **Contract:** new `openapi/merchant-inventory.yaml` (typed schemas + `{success,data}`
  wrappers), wired into `merchant-api.yaml` (paths + tag). `check_openapi_refs.py` → OK
  across 13 files.
- **Wired Orders restock** (`OrderService`): refund/cancel now call `InventoryService.restock`
  per line item when the request's `restock` flag is set (was a documented no-op) — adds an
  `add`/`return` ledger row at the default location. New dep edge: orders → inventory
  (no cycle; inventory → products only).
- **Generator names used:** `InventoryLocation`/`InventoryLocationListResponse`/
  `InventoryLocationResponse`, `CreateLocationRequest`/`UpdateLocationRequest`,
  `InventoryLevel`/`InventoryLevelListResponse(+Data)`, `AdjustInventoryRequest`
  (`ModeEnum`/`ReasonEnum`)/`AdjustInventoryResult`/`InventoryAdjustment`/
  `InventoryAdjustmentResponse`/`InventoryAdjustmentListResponse(+Data)`;
  `deleteInventoryLocation` → `ModelApiResponse`.
- **Build:** `test-compile` clean on JDK 25 (exit 0). **Not done:** no live run — the
  `V9` backfill, level joins, adjust/restock + total resync, and the Orders→Inventory
  wiring are all unexercised.

### 2026-06-22 — Phase 9: Analytics (compiled; final MVP roadmap item — Phases 0–9 done)
- **Added `com.merchie.modules.analytics`** — read-only dashboard aggregation; owns
  **no tables and adds no migration** (aggregates the existing Orders/Products/
  Customers data). Layers:
  - `repository/AnalyticsOrderRepository` — a narrow `Repository<OrderEntity,UUID>`
    (not `JpaRepository`; Analytics never writes) with JPQL aggregates: `sumRevenue`
    / `countOrders` over a `[start,end)` window, `revenueRows` (`[createdAt,total]`
    for chart bucketing), and `topProducts` (group-by over `OrderLineItemEntity`,
    `[productId,title,sum(qty),sum(total)]` ordered by revenue desc, limited via
    `Pageable`). **Revenue/units exclude `cancelled` orders; order counts include all.**
  - `repository/AnalyticsProductRepository` — `countActiveProducts`,
    `countOutOfStockProducts` (active products whose every variant tracks inventory
    and is ≤0; products with an untracked variant or none are not counted), and
    `findImageUrls` (primary-image lookup for top products).
  - `service/MerchantAnalyticsService` (`@Transactional(readOnly=true)`): **overview**
    (revenue today/7d/30d + 30d-vs-prior-30d change%, orders today/yesterday/delta,
    total + new-this-week customers [reuses `CustomerRepository.count` + a
    `createdAt>=` spec], active + out-of-stock products); **revenueChart** (daily
    buckets for 7/30/90d, monthly for 12m; zero-filled `LinkedHashMap` buckets folded
    from `revenueRows`; always computes `changePct` vs the previous equal-length
    window, echoes `previousPeriodDataPoints` only when `compareWithPrevious`);
    **topProducts** (maps the group-by rows, assigns `rank`, resolves primary image);
    **recentOrders** (reuses `OrderService.list(0,10,…)` → `OrderSummary`). All
    windows computed in **UTC**; money/pct rounded to 2 dp.
  - `web/MerchantAnalyticsApiDelegateImpl` — thin `{success,data}` envelope wrapping.
- **Generator names used:** `GetMerchantAnalyticsOverview200Response(+Data)`,
  `GetMerchantRevenueChart200Response(+Data, +DataDataPointsInner)`,
  `GetTopProducts200Response(+DataInner)`, `GetRecentOrders200Response` (data is
  `List<OrderSummary>`).
- **Design note:** dedicated analytics `Repository` projections (rather than adding
  query methods to the feature repos) keep Analytics self-contained and the feature
  modules untouched — matching the "aggregation only, no new tables" plan. They
  reference other modules' entities read-only (established precedent: Collections→Products).
- **Build:** `test-compile` clean on JDK 25 (exit 0). **Not done:** no live run —
  all aggregate queries, the cross-entity join, bucketing, and change% are unexercised.

### 2026-06-22 — Phase 8: EmailService + AiContentService + CSV (compiled; retires all 501 stubs)
- **`com.merchie.email`** — `EmailService` (interface: `send(to, subject, body)`) +
  `LoggingEmailService` (dev: logs). Wired into `AuthService.forgotPassword` (sends
  the reset token by email instead of logging it) and `OrderService`
  (`notifyCustomer` on fulfill/refund/cancel; new `resendConfirmation`).
- **`com.merchie.content`** — `AiContentService` (interface) + `ProductDescriptionPrompt`
  (record) + `TemplateAiContentService` (deterministic en/ar copy from the product's
  own attributes; a Claude-backed impl, e.g. `claude-sonnet-4-6`, is the prod target).
  Wired into `ProductService.generateDescription` (returns copy; does not persist).
- **`com.merchie.csv`** — `CsvWriter` (RFC-4180 writer), `CsvReader` (RFC-4180 parser →
  header-keyed rows; BOM-tolerant), `CsvSupport.download` (builds the
  `ResponseEntity<Resource>` CSV download). Wired:
  - `ProductService.exportCsv(status)` + `importCsv(file)` (creates one product/row,
    optional single price variant; returns count) → delegate `exportProducts` /
    `importProducts` (202 + synthetic `jobId`, synchronous).
  - `OrderService.exportCsv(status, startDate, endDate)` (extracted a shared
    `filterSpec` from `list`) → delegate `exportOrders`.
  - `CustomerService.exportCsv()` → delegate `exportCustomers`.
- **Retrofitted delegates:** Products `generateProductDescription`/`importProducts`/
  `exportProducts`; Orders `resendOrderConfirmation`/`exportOrders`; Customers
  `exportCustomers`. **Every generated endpoint is now implemented (no 501s).**
- **Generator names used:** `GenerateDescriptionRequest`(+`LanguageEnum`)/
  `GenerateDescriptionResponse(+Data)`, `ImportProducts202Response(+Data)`;
  exports return `org.springframework.core.io.Resource`.
- **Build:** `test-compile` clean on JDK 25 (BUILD SUCCESS). **Not done:** no live
  run — CSV parse/import/export, email dispatch (logged), and AI copy are unexercised.

### 2026-06-21 — Phase 7: Builder module (compiled, not yet runtime-verified)
- **Added `com.merchie.modules.builder`** (`V8__builder.sql`) — one module covering
  4 storefront-builder concerns, each its own entity + repository:
  - **Builder pages** (`builder_pages`, keyed by `slug`): `listBuilderPages`,
    `getBuilderPage(slug)`, `saveBuilderPage(slug)` (**upsert**; sets `publishedAt`
    on first publish). `sections` stored as jsonb `List<Map>`.
  - **Theme** (`theme_settings`, one row/tenant, lazy-created via
    `findFirstByOrderByCreatedAtAsc` + `getOrCreateTheme`): `getThemeSettings`,
    `updateThemeSettings`. Enum fields (`fontFamily`, `borderRadiusStyle`) stored as
    string values; `UpdateThemeRequest` merges its top-level `templateId` and nested
    `settings`.
  - **Store pages** (`store_pages`, HTML + SEO): full CRUD; create/rename guard slug
    uniqueness (409), patch-style update.
  - **Navigation** (`navigation_menus`, keyed by `handle`): `getNavigationMenus`,
    `updateNavigationMenu(handle)` (**upsert**). `items` (possibly-nested link tree)
    stored as jsonb `List<Map>`.
- **`BuilderMapper`** converts the jsonb `List<Map>` blobs to/from the typed
  generated models (`BuilderSection`, `NavigationMenuItem`) via
  `tools.jackson.databind.ObjectMapper.convertValue` (array conversion), keeping the
  entities decoupled from the generated DTOs. No contract changes were needed.
- **Generator names used:** `ListBuilderPages200Response(+DataInner)`,
  `GetBuilderPage200Response`, `BuilderPage`/`BuilderSection`/`SaveBuilderPageRequest`,
  `GetThemeSettings200Response`/`ThemeSettings`(+`FontFamilyEnum`/
  `BorderRadiusStyleEnum`)/`UpdateThemeRequest`, `ListStorePages200Response`/
  `CreateStorePage201Response`/`StorePage`/`CreatePageRequest`,
  `GetNavigationMenus200Response(+DataInner)`/`NavigationMenuItem`/
  `UpdateNavigationRequest`.
- **Build:** `test-compile` clean on JDK 25 (BUILD SUCCESS). **Not done:** no live
  run — the jsonb section/nav trees + `convertValue` round-trips are unexercised.

### 2026-06-21 — Phase 6: StorageService + Media + Settings (compiled, not yet runtime-verified)
- **Added `com.merchie.storage`** — `StorageService` (interface: `store`/`delete`/
  `keyForUrl`), `StoredFile` (record), `LocalStorageService` (writes per-tenant
  `<tenant>/<folder>/<uuid>.<ext>` under `storage.local.base-dir`, path-traversal
  guarded; reverses URLs back to keys for deletion), `StorageWebConfig` (static
  resource handler serving `storage.public-path-pattern` → the base dir). Config in
  `application.yaml` (`storage.local.base-dir`, `storage.public-base-url`,
  `storage.public-path-pattern`). **SecurityConfig:** added `GET /uploads/**`
  permitAll so served files are public (additive; auth chain unchanged).
- **Added `com.merchie.modules.media`** (`V6__media.sql`, `media_assets`):
  `MediaAssetEntity` (`variants` jsonb, `storageKey` for deletion), repo
  (Specification: search/folder/mimeType), mapper, service (upload via
  `StorageService`, list, update alt/folder, delete [removes stored bytes]),
  delegate. `variants` (thumbnails) not generated yet — empty.
- **Added `com.merchie.modules.settings`** (`V7__settings.sql`, `store_settings`,
  one row/tenant created lazily): `StoreSettingsEntity` (address/shipping/tax as
  jsonb `Map`), repo (`findFirstByOrderByCreatedAtAsc`), mapper (uses
  `tools.jackson.databind.ObjectMapper.convertValue` for the address blob → `Address`),
  service (`getOrCreate`; general patch; shipping/tax GET+PUT storing the raw blob;
  logo upload via `StorageService`), delegate.
- **Enriched `merchant-settings.yaml`** — shipping/tax GET+PUT now return
  `SettingsSectionResponse {success, data: object}` instead of the data-less
  `ApiResponse`. `check_openapi_refs.py` OK; regenerated.
- **Retrofitted Products images** — `ProductService` now injects `StorageService`
  and implements `addImage`/`deleteImage`/`reorderImages`; the delegate overrides
  `uploadProductImage`/`deleteProductImage`/`reorderProductImages` (previously the
  generated 501s).
- **Generator names used:** `MediaAsset`, `MediaListResponse(+Data)`,
  `MediaUploadResponse`, `UpdateMedia200Response`, `UpdateMediaRequest`;
  `StoreSettings`/`StoreSettingsResponse`, `SettingsSectionResponse`,
  `UpdateGeneralSettingsRequest`/`UpdateShippingRequest`/`UpdateTaxRequest`;
  `UploadProductImage201Response`, `ReorderImagesRequest`, `ProductImage`.
- **Build:** `test-compile` clean on JDK 25 (BUILD SUCCESS). **Not done:** no live
  run — file write/serve, the `/uploads/**` permit, jsonb, and `convertValue` are
  all unexercised.

### 2026-06-21 — Discounts (Phase 4) + Orders (Phase 5) modules (compiled, not yet runtime-verified)
- **Added `com.merchie.modules.discounts`:** `DiscountEntity` (single table;
  `targetIds` jsonb via `@JdbcTypeCode(SqlTypes.JSON)`; `usedCount`/`isActive`
  stored), repo (`existsByCode` + Specification for the `isActive` filter),
  mapper (patch-style `applyRequest` shared by create/update), service (list,
  get, create [code-conflict → 409], update, deactivate, **bulkGenerate** —
  unique `prefix + 6-char` codes from an unambiguous alphabet, deduped vs. batch
  and DB), delegate (note: the generator deduped create/get/update bodies into the
  single `CreateDiscount201Response`; bulk → `BulkGenerateDiscounts201Response`).
  `V4__discounts.sql`.
- **Added `com.merchie.modules.orders`:** 4 entities — `OrderEntity` (owns line
  items / timeline / fulfillments; shipping+billing as `OrderAddress` jsonb VOs;
  statuses stored as strings), `OrderLineItemEntity`, `OrderTimelineEntity`,
  `FulfillmentEntity` — plus `OrderRepository` (`JpaSpecificationExecutor` +
  `findByCustomerId`), `OrderMapper` (summary/detail; `itemCount` from line-item
  quantities; `OrderDetailAllOfFulfillments` for the inline fulfillment model),
  `OrderService`, delegate. **No create endpoint** (orders originate from the
  storefront checkout). MVP: list (search + status/financial/fulfillment + date
  range on `createdAt`), get detail, **fulfill** (adds a fulfillment + sets
  status + timeline), **refund** (sets refunded vs. partially_refunded by amount),
  **cancel** (status/cancelReason/cancelledAt), **addNote** (timeline). Each action
  appends an `order_timeline` entry with `createdBy` = the authenticated merchant
  (`SecurityUtils.require()`). `restock`/`notifyCustomer` are accepted no-ops;
  resend-confirmation + CSV export left as generated 501s. `V5__orders.sql`.
- **Wired Customers `GET /{id}/orders`** to `OrderService.listByCustomer` (was an
  empty-page stub); the customers delegate now injects `OrderService`.
- **Generator names used:** `Discount`, `DiscountListResponse(+Data)`,
  `CreateDiscount201Response`, `BulkGenerateDiscounts201Response(+Data)`,
  `CreateDiscountRequest`/`BulkGenerateDiscountsRequest` (+ `AppliesToEnum`),
  `DiscountType`; `OrderSummary`/`OrderDetail`/`OrderListResponse(+Data)`/
  `OrderDetailResponse`/`OrderLineItem`/`OrderTimelineEntry`/
  `OrderDetailAllOfFulfillments`, `OrderStatus`/`FinancialStatus`/
  `FulfillmentStatus`, `FulfillOrderRequest`/`RefundOrderRequest`/
  `CancelOrderRequest` (+ `ReasonEnum`)/`AddOrderNoteRequest`.
- **Build:** `test-compile` clean on JDK 25 (BUILD SUCCESS). **Not done:** no live
  run; jsonb columns + date filters + the customer-orders join are unexercised.

### 2026-06-21 — Customers (Phase 2) + Collections (Phase 3) modules (compiled, not yet runtime-verified)
- **Added `com.merchie.modules.customers`:**
  - `entity/`: `CustomerEntity` (owns `customer_addresses` via `cascade=ALL`+
    `orphanRemoval`, `@OrderBy("position")`; `tags` as `@ElementCollection`;
    `totalOrders`/`totalSpent` denormalized aggregates kept at 0 until Orders),
    `CustomerAddressEntity` (maps to the shared `Address` API model, which has no id).
  - `repository/CustomerRepository` (`JpaRepository` + `JpaSpecificationExecutor`).
  - `mapper/CustomerMapper`: entity⇄DTO; derives `fullName` and summary
    `city`/`country` from the first loaded address (map inside the tx).
  - `service/CustomerService` (`@Transactional`): list (paged + sorted +
    Specification: search over email/name/phone, minSpent/maxSpent on totalSpent),
    get, partial update, `requireExists` (for the orders sub-resource).
  - `web/MerchantCustomersApiDelegateImpl`: list/get/patch; `GET /{id}/orders`
    verifies the customer then returns an **empty `OrderListResponse`** until Orders
    lands; CSV export left as the generated 501.
  - `db/migration/tenant/V2__customers.sql` — `customers`, `customer_tags`,
    `customer_addresses`.
- **Added `com.merchie.modules.collections`:**
  - `entity/`: `CollectionEntity` (owns `collection_products` membership rows;
    `rules` jsonb via `@JdbcTypeCode(SqlTypes.JSON)` → `Map<String,Object>`),
    `CollectionProductEntity` (soft `productId` reference — no FK, so a collection
    can outlive a hard-deleted product).
  - `repository/`: `CollectionRepository` (`existsBySlug` + Specification for the
    `type` filter), `CollectionProductRepository`
    (`findProductIdsByCollectionId`, ordered).
  - `mapper/CollectionMapper`: summary (productCount from membership size) + detail
    (the service resolves membership ids into live `ProductSummary`s).
  - `service/CollectionService` (`@Transactional`): list (type filter), get
    (resolves products via the Products repo+mapper, preserving membership order
    and skipping deleted products), create (slug-conflict → 409), update, delete,
    addProducts (append, skip dupes, 404 unknown product), removeProduct, reorder.
  - `web/MerchantCollectionsApiDelegateImpl`: all endpoints MVP-implemented.
  - `db/migration/tenant/V3__collections.sql` — `collections`, `collection_products`.
- **Contract:** rewrote `openapi/merchant-collections.yaml` to add named typed
  schemas (`CollectionSummary`/`CollectionDetail`/`CollectionListResponse`/
  `CollectionResponse`/`CollectionDetailResponse`/`CollectionProductIds`) so
  get/create/update return real bodies instead of the generic `ApiResponse`;
  `CollectionDetail.products` cross-refs `merchant-products.yaml#ProductSummary`.
  `check_openapi_refs.py` → OK across 12 files.
- **Wired** the deferred `collectionId` filter in `ProductService.list`: injects
  `CollectionProductRepository`, looks up the collection's ordered member ids and
  adds an `id IN (...)` predicate (empty membership short-circuits to an empty page).
- **Generator names used:** `CustomerSummary`/`CustomerDetail`/`CustomerListResponse`/
  `CustomerListResponseData`/`CustomerDetailResponse`/`UpdateCustomerRequest`,
  `Address`, `OrderListResponse`/`OrderListResponseData`; `CollectionSummary`/
  `CollectionDetail`/`CollectionListResponse(+Data)`/`CollectionResponse`/
  `CollectionDetailResponse`/`CreateCollectionRequest`/`UpdateCollectionRequest`/
  `CollectionProductIds`, `ModelApiResponse`, `PageMeta`, `ProductSummary`.
- **Build:** `test-compile` clean on JDK 25 (BUILD SUCCESS). **Not done:** no live
  run against the tenant DB; `rules` jsonb mapping + `collectionId` filter unexercised.

### 2026-06-21 — Products feature module (first tenant slice; compiled, not yet runtime-verified)
- **Added `com.merchie.modules.products`:**
  - `entity/`: `ProductEntity` (catalog root; owns options/variants/images via
    `cascade=ALL`+`orphanRemoval`, `@OrderBy("position")`; `tags` as an
    `@ElementCollection`; `@CreationTimestamp`/`@UpdateTimestamp`),
    `ProductVariantEntity`, `ProductOptionEntity` (values as ordered
    `@ElementCollection`), `ProductImageEntity`.
  - `repository/`: `ProductRepository` (`JpaRepository` + `JpaSpecificationExecutor`
    for optional status/search predicates; `existsBySlug`),
    `ProductVariantRepository` (`findByIdAndProductId`).
  - `mapper/ProductMapper` (`@Component`): entity⇄DTO; derives summary aggregates
    (min/max price, total inventory, variant count, primary image URL) from the
    loaded child collections — so mapping must happen inside the service tx.
  - `service/ProductService` (`@Transactional`): list (paged + sorted +
    Specification filter), get, create (auto unique-slug via NFD slugify +
    `-2/-3…` de-dupe; nested options+variants; `saveAndFlush` so timestamps/ids
    populate before mapping), partial update, archive (soft delete → `archived`),
    bulk activate/draft/archive/delete, add/update/delete variant.
  - `web/MerchantProductsApiDelegateImpl` (`@Service`): thin mapping to the
    generated `MerchantProductsApiDelegate`. Image upload, AI description, and
    CSV import/export are **left as the generated 501 defaults** (infra not built).
- **Added `db/migration/tenant/V1__products.sql`** — `products`, `product_tags`,
  `product_options`, `product_option_values`, `product_variants`,
  `product_images` (snake_case to match Hibernate's naming strategy). Creates the
  formerly-missing `db/migration/tenant` dir, so `TenantDataSourceProvider`'s
  first-connect Flyway run now has migrations to apply.
- **Fixed:** `ControlSchemaInitializer` demo-tenant seed now stores the
  `merchant_demo` DB credentials as the **control datasource user/pass**
  (injected via `@Value`) instead of hardcoded `postgres/postgres` — resolves the
  prior "tenant pool can't authenticate with `123`" gotcha.
- **Generator names used (verify if they drift):** `ProductListResponseData`,
  `ProductResponse`, `ProductDetailResponse`, `AddProductVariant201Response`,
  `ModelApiResponse`, `PageMeta`, `ProductStatus` (enum, `.getValue()`).
- **Build:** `test-compile` clean on JDK 25. **Not done:** no live run against the
  tenant DB yet (next step §2a); `collectionId` list filter deferred to Collections.

### 2026-06-21 — Refactor: control repositories → `control/repository` sub-package
- Moved `MerchantAccountRepository`, `RefreshTokenRepository`,
  `PasswordResetTokenRepository`, `TenantRegistryRepository` from
  `com.merchie.control` into `com.merchie.control.repository` (domain records,
  service, config stay in `com.merchie.control`). Updated imports in `AuthService`
  + `TenantRegistryService`. `test-compile` clean on JDK 25. No behavior change.

### 2026-06-21 — Auth + Security slice (DONE, runtime-verified)
- **Added:** `security/{SecurityConfig, JwtAuthenticationFilter, JwtAuthErrorHandler,
  SecurityUtils}` (+ pre-existing `JwtService`, `AuthenticatedMerchant`),
  `modules/auth/service/AuthService`, `modules/auth/web/AuthApiDelegateImpl`,
  `control/ControlSchemaInitializer`, `db/migration/control/V1__control_schema.sql`,
  a `PasswordEncoder` (BCrypt) bean.
- **Fixed:** dead base-path key in `application.yaml`
  (`openapi.merchantAPI` → `openapi.merchant`); avoided the Jackson 3
  (`com.fasterxml.jackson.databind` no longer exists) trap in `JwtAuthErrorHandler`.
- **Security model:** stateless; public = `POST /api/v1/auth/{merchant/login,
  refresh,forgot-password,reset-password}`; everything else authenticated.
- **Verified live** (local `merchie_control`, dev profile, `CONTROL_DB_PASS=123`):
  login `200` (tokens + user + store) · `GET /auth/me` w/ token `200` · w/o token
  `401` · refresh `200` (new access) · wrong password `401` · logout `204` then
  refresh `401` (revocation enforced) · forgot-password `200` (enumeration-safe).
- **Not done:** email delivery for forgot/reset (token is logged); no tenant
  feature modules yet.
- **Docs/memory:** corrected `PLAN-02.md` + memory from the stale "single-DB /
  nothing implemented" to the real DB-per-tenant + control-plane state.

### (prior, reconstructed) — Infrastructure
- Control plane (`com.merchie.control.*`), tenant multi-tenancy
  (`com.merchie.multitenancy.*`), `config/JpaMultiTenancyConfig`, `application.yaml`,
  `pom.xml` (security + jjwt + flyway + postgres + OpenAPI codegen),
  `common/error/*`. OpenAPI split contract under `openapi/`.

## 5. Quick verify recipe

```bash
createdb -U postgres merchie_control   # one-time
JAVA_HOME="/c/Program Files/Java/jdk-25" CONTROL_DB_PASS=123 \
  ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev
# login → returns accessToken/refreshToken:
curl -s -X POST localhost:8080/api/v1/auth/merchant/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"owner@demo.test","password":"password123","storeSlug":"demo"}'
# authenticated profile:
curl -s localhost:8080/api/v1/auth/me -H "Authorization: Bearer <accessToken>"
```
