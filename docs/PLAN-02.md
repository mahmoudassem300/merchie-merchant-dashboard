# PLAN-02 — Merchant Dashboard: Services & Repositories

> **Scope:** this repository is the **merchant dashboard backend only**. No
> super-admin / platform features live here (tenants, billing, plans, leads,
> platform analytics, announcements, public marketing endpoints are owned by a
> **separate admin project**). Only merchants authenticate here.
>
> **Data architecture:** **database-per-tenant + a control plane** (confirmed
> 2026-06-21). A `@Primary` JdbcTemplate-only **control DB** (`merchie_control`,
> admin-owned) holds `merchant_accounts`, `tenant_datasources`, `refresh_tokens`,
> `password_reset_tokens`. Each merchant's store data lives in its **own tenant
> DB**, reached through Hibernate DATABASE multi-tenancy
> (`com.merchie.multitenancy.*` + `config/JpaMultiTenancyConfig`); the JWT filter
> binds the tenant per request. The control DB is deliberately outside the JPA
> persistence unit, and the only `PlatformTransactionManager` drives the tenant
> unit — so control-plane services use JdbcTemplate, never `@Transactional`.

## 1. How code is generated and wired

`openapi-generator-maven-plugin` (spring generator, **delegate pattern**) runs on
`generate-sources` from `openapi/merchant-api.yaml`. For each OpenAPI tag it
generates, into `target/generated-sources/openapi`:

- `com.merchie.api.XxxApi` — interface with the request mappings
- `com.merchie.api.XxxApiController` — `@Controller` that delegates
- `com.merchie.api.XxxApiDelegate` — interface, default methods return `501`
- `com.merchie.api.model.*` — DTOs (note: spec `ApiResponse` → `ModelApiResponse`)

We implement each delegate with a `@Service` bean. Unimplemented endpoints stay
live and return `501` until a delegate bean exists. Generator scaffolding is
suppressed via `<supportingFilesToGenerate>ApiUtil.java`.

### Layering (per feature) — `com.merchie.modules.<feature>`

```
web        XxxApiDelegateImpl   (@Service) — thin; maps HTTP ⇄ service
service    XxxService / XxxServiceImpl     — business rules, @Transactional
mapper     XxxMapper            (@Component) — entity ⇄ generated model
repository XxxRepository        (Spring Data JPA)
entity     XxxEntity            (JPA @Entity)
```

Rules: delegates never touch repositories; services never touch generated
request/response envelopes beyond what they return; mappers hold all entity⇄DTO
conversion. Errors via `com.merchie.common.error` (`BusinessException` +
`GlobalExceptionHandler` → `ErrorResponse` envelope). No Lombok (JDK 25).

> **Done (2026-06-21, compiles on JDK 25):** the control plane
> (`com.merchie.control.*`), multitenancy (`com.merchie.multitenancy.*` +
> `config/JpaMultiTenancyConfig`), and the **Auth + Security slice** —
> `security/{JwtService,JwtAuthenticationFilter,SecurityConfig,JwtAuthErrorHandler,
> SecurityUtils}`, `modules/auth/{service/AuthService,web/AuthApiDelegateImpl}`,
> `db/migration/control/V1__control_schema.sql`, and dev-only
> `ControlSchemaInitializer` (seeds `owner@demo.test`/`password123`, store `demo`).
> Not yet runtime-tested. **Next reference slice: Products** (first tenant feature
> module) + the empty `db/migration/tenant` migrations.

## 2. Generated API surface (10 tags / delegates to implement)

`AuthApiDelegate`, `MerchantAnalyticsApiDelegate`, `MerchantProductsApiDelegate`,
`MerchantCollectionsApiDelegate`, `MerchantOrdersApiDelegate`,
`MerchantCustomersApiDelegate`, `MerchantDiscountsApiDelegate`,
`MerchantMediaApiDelegate`, `MerchantSettingsApiDelegate`,
`MerchantBuilderApiDelegate`.

## 3. Repositories & services per feature

Auth's repositories live in the **control DB** (`merchie_control`, JdbcTemplate).
Every other feature's tables live in the calling merchant's **tenant DB** (JPA,
multi-tenant) — never the control DB.

| Feature (tag) | Delegate | Service | Repositories → (Entity → table) |
|---|---|---|---|
| Auth ✅ | `AuthApiDelegateImpl` | `AuthService` | **control DB, JdbcTemplate (not JPA):** `MerchantAccountRepository` (`merchant_accounts`), `RefreshTokenRepository` (`refresh_tokens`), `PasswordResetTokenRepository` (`password_reset_tokens`), `TenantRegistryRepository` (`tenant_datasources`) — all in `com.merchie.control.repository` |
| Merchant - Products | `MerchantProductsApiDelegateImpl` | `ProductService` | `ProductRepository` (`ProductEntity` → `products`), `ProductVariantRepository` (`product_variants`), `ProductImageRepository` (`product_images`), `ProductOptionRepository` (`product_options`) |
| Merchant - Collections | `MerchantCollectionsApiDelegateImpl` | `CollectionService` | `CollectionRepository` (`collections`), `CollectionProductRepository` (`collection_products` — join + `position`) |
| Merchant - Orders | `MerchantOrdersApiDelegateImpl` | `OrderService` | `OrderRepository` (`orders`), `OrderLineItemRepository` (`order_line_items`), `OrderTimelineRepository` (`order_timeline`), `FulfillmentRepository` (`fulfillments`) |
| Merchant - Customers | `MerchantCustomersApiDelegateImpl` | `CustomerService` | `CustomerRepository` (`customers`), `CustomerAddressRepository` (`customer_addresses`) |
| Merchant - Discounts | `MerchantDiscountsApiDelegateImpl` | `DiscountService` | `DiscountRepository` (`discounts`) |
| Merchant - Media | `MerchantMediaApiDelegateImpl` | `MediaService` | `MediaAssetRepository` (`media_assets`) |
| Merchant - Settings | `MerchantSettingsApiDelegateImpl` | `SettingsService` | `StoreSettingsRepository` (`store_settings`; shipping/tax as `jsonb`) |
| Merchant - Builder | `MerchantBuilderApiDelegateImpl` | `BuilderService` | `BuilderPageRepository` (`builder_pages`; sections `jsonb`), `StorePageRepository` (`store_pages`), `ThemeSettingsRepository` (`theme_settings`), `NavigationMenuRepository` (`navigation_menus`; items `jsonb`) |
| Merchant - Analytics | `MerchantAnalyticsApiDelegateImpl` | `MerchantAnalyticsService` | **none** — read-only aggregation over orders/products/customers |

### Schemas that are NOT entities (never create a repository for these)
Envelopes (`ApiResponse`, `ErrorResponse`, `PageMeta`, every `*Response`),
request DTOs (`Create*`/`Update*`), read projections (`ProductSummary`,
`OrderSummary`, `CustomerSummary`…), computed aggregates (all of Analytics), and
value objects embedded in a parent row (`Address`, `ShippingZone`,
`ShippingRate`, `BuilderSection`, `NavigationMenuItem`).

## 4. Infrastructure services (no repository / no entity)

- `security/JwtService` — mint/validate merchant access & refresh tokens.
- `security/SecurityConfig` + `JwtAuthenticationFilter` — protect all
  `/merchant/**` and `/auth/me|logout`; leave login/refresh/forgot/reset open.
- `storage/StorageService` — file upload/CDN (media, product images, store logo).
- `email/EmailService` — order confirmation, password reset.
- `content/AiContentService` — AI product descriptions.
- `csv/ProductCsvService`, `OrderCsvService`, `CustomerCsvService` — import/export.

## 5. Totals

- **Delegates:** 10 · **Feature services:** 10
- **Repositories: 20** (all to do)
  - Auth (3): `MerchantUser`, `RefreshToken`, `PasswordResetToken`
  - Products (4): `Product`, `ProductVariant`, `ProductImage`, `ProductOption`
  - Collections (2): `Collection`, `CollectionProduct`
  - Orders (4): `Order`, `OrderLineItem`, `OrderTimeline`, `Fulfillment`
  - Customers (2): `Customer`, `CustomerAddress`
  - Discounts (1): `Discount`
  - Media (1): `MediaAsset`
  - Settings (1): `StoreSettings`
  - Builder (4): `BuilderPage`, `StorePage`, `ThemeSettings`, `NavigationMenu`
- **No repository:** Merchant - Analytics.

## 6. Suggested build order

1. ✅ `JwtService` + Auth + `SecurityConfig` — done; unblocks every secured endpoint.
2. Products (reference slice) → Collections → Customers → Orders → Discounts.
3. Media + `StorageService`; Settings; Builder.
4. Analytics last (reads everything else).

## 7. Local run

`application.yaml` points the control plane at `merchie_control`, overridable via
env (`CONTROL_DB_URL`/`CONTROL_DB_USER`/`CONTROL_DB_PASS`). Per-tenant DB coords
come from the `tenant_datasources` registry. One-time (control DB must exist
before boot; the dev profile then applies its schema + demo seed):

```bash
createdb -U postgres merchie_control
createdb -U postgres merchant_demo   # the seeded demo tenant's store DB
JAVA_HOME="/c/Program Files/Java/jdk-25" \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# then: POST /api/v1/auth/merchant/login {email:owner@demo.test, password:password123, storeSlug:demo}
```

Control schema lives in `src/main/resources/db/migration/control`; each tenant
feature's tables go in `db/migration/tenant` as `V00X__*.sql` (Flyway owns both;
Hibernate `ddl-auto: none`). In prod the admin project owns `merchie_control`, so
`ControlSchemaInitializer` is `@Profile("dev")` only.
