# CLAUDE.md — Merchie Merchant Dashboard (Backend)

Reference for implementing in this repo. Read this first, then check
`docs/PROGRESS.md` for the exact last-completed / next-step state.

> **Two living docs:** `docs/PROGRESS.md` is the rolling continuation log — the
> single source of truth for "what's done, what's next." **Update it at the end
> of every task** (see [Progress tracking](#progress-tracking)). `docs/PLAN-02.md`
> is the per-feature service/repository reference. `docs/PLAN-01.md` and
> `docs/SRS-ADDENDUM-v1.1.md` are STALE (old combined admin+merchant platform with
> DB-per-tenant + Redis) — ignore them.

---

## 1. Scope

This repository is the **merchant dashboard backend ONLY**. There are **no**
super-admin / platform features here (tenant provisioning, billing, plans, leads,
platform analytics, announcements, public marketing) — those belong to a
**separate admin project**. Only merchants authenticate against this service.

## 2. Tech stack

| Concern | Choice |
|---|---|
| Language / build | **Java 25**, Maven (wrapper `./mvnw`) |
| Framework | **Spring Boot 4.1.0** (Spring Framework 7, Spring Security 7) |
| JSON | **Jackson 3** — databind is `tools.jackson.databind.*`, NOT `com.fasterxml.jackson.databind.*` (only annotations stayed at `com.fasterxml.jackson.annotation.*`) |
| Persistence | Spring Data JPA + Hibernate (**DATABASE multi-tenancy**) |
| Migrations | Flyway (control schema + per-tenant schema); Hibernate `ddl-auto: none` |
| Auth | JWT via **jjwt 0.12.6** (HS256 access tokens + opaque refresh tokens), BCrypt |
| API contract | OpenAPI 3 (split files) → `openapi-generator-maven-plugin` (spring delegate pattern + typescript-angular) |
| No Lombok | Avoided (JDK 25 friction) — write plain getters/records |

## 3. Build & run

**The build REQUIRES JDK 25.** The machine default `JAVA_HOME` is JDK 11, which
fails with *"release version 25 not supported"* even though `javac` on PATH is 25
(Maven obeys `JAVA_HOME`, not PATH). JDK 25 is at `C:\Program Files\Java\jdk-25`.

```bash
# Compile (also regenerates OpenAPI sources via generate-sources)
JAVA_HOME="/c/Program Files/Java/jdk-25" ./mvnw -q -DskipTests test-compile

# Run locally (dev profile applies the control schema + seeds a demo merchant)
createdb -U postgres merchie_control          # one-time; control DB must exist before boot
createdb -U postgres merchant_demo            # one-time; the seeded demo tenant's store DB
JAVA_HOME="/c/Program Files/Java/jdk-25" CONTROL_DB_PASS=123 \
  ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev
```

- **This machine's Postgres superuser password is `123`** (not the `postgres`
  default the config falls back to) — pass `CONTROL_DB_PASS=123`.
- App serves on `http://localhost:8080`, base path **`/api/v1`**.
- Dev seed: `owner@demo.test` / `password123`, store slug `demo`.
- Postgres client tools: `C:\Program Files\PostgreSQL\18\bin` (not on PATH).

## 4. Architecture — database-per-tenant + control plane

Two planes, two databases (never mix them):

**Control plane** (`com.merchie.control`) — the admin-owned `merchie_control`
database, reached ONLY via a `@Primary` `controlJdbcTemplate` (deliberately NOT
JPA, so it stays out of the tenant persistence unit). Holds: `merchant_accounts`,
`tenant_datasources` (the registry mapping store → its DB coords), `refresh_tokens`,
`password_reset_tokens`.

**Tenant plane** (`com.merchie.multitenancy` + `config/JpaMultiTenancyConfig`) —
each merchant's store data lives in **its own database**, accessed through
Hibernate DATABASE multi-tenancy. Per-tenant Hikari pools are built lazily and
Flyway-migrated on first connect from `classpath:db/migration/tenant`.

**Request lifecycle (protected endpoints):**
1. `JwtAuthenticationFilter` reads `Authorization: Bearer <jwt>`, calls
   `JwtService.parseAccessToken` → `AuthenticatedMerchant` (carries `tenantId`).
2. Filter binds `TenantContext.setTenant(tenantId)` (thread-local) + sets the
   Spring SecurityContext, and **clears `TenantContext` in a `finally`** (no leak
   across pooled threads).
3. `TenantIdentifierResolver` reads `TenantContext`; `TenantConnectionProvider`
   asks `TenantDataSourceProvider` for that tenant's pool → Hibernate runs the
   query against the merchant's DB.
4. No tenant bound → resolver returns a sentinel the connection provider refuses,
   so a stray query outside a request fails loudly instead of hitting a random DB.

Auth endpoints (login/refresh/logout/forgot/reset/me) touch **only** the control
DB; they never open a tenant DB.

### Layering per feature — `com.merchie.modules.<feature>`

```
web        XxxApiDelegateImpl  (@Service)   thin; maps HTTP DTO ⇄ service. implements generated XxxApiDelegate
service    XxxService          (@Service)   business rules. @Transactional ONLY for tenant-DB work (see rule below)
mapper     XxxMapper           (@Component) entity ⇄ generated model
repository XxxRepository       (Spring Data JPA)  tenant DB
entity     XxxEntity           (@Entity)    tenant DB table
```
Rules: delegates never touch repositories; mappers hold all entity⇄DTO
conversion; errors via `common/error` (`BusinessException` →
`GlobalExceptionHandler` → `ErrorResponse` envelope).

## 5. OpenAPI-first workflow

- The contract lives in `openapi/` as **feature-vertical** files: each owns its
  paths AND schemas; shared schemas/params/responses live in `common.yaml`.
  **`merchant-api.yaml`** is the root that `$ref`s the feature paths and is the
  **generator entry point**. Edit the split files directly.
- `./mvnw generate-sources` (runs on every build) generates, per OpenAPI tag,
  into `target/generated-sources/openapi`:
  - `com.merchie.api.XxxApi` (interface), `XxxApiController` (`@Controller`,
    base path `${openapi.merchant.base-path:/api/v1}`), `XxxApiDelegate`
    (default methods return **501** until a `@Service` implements it),
    `com.merchie.api.model.*` (DTOs).
- Also generates a typescript-angular client into `clients/angular/` (gitignored;
  no Angular app yet).
- `scripts/check_openapi_refs.py` validates cross-file `$ref`s resolve.
- **Naming gotchas (generator-specific — verify against generated code):**
  - spec `ApiResponse` → class **`ModelApiResponse`** (name clash).
  - inline response `data` objects → `XxxResponseData` (e.g. `MerchantLoginResponseData`).
  - inline operation responses → `<operationId>200Response` (e.g. `GetCurrentUser200Response`).
  - base-path property key is `openapi.merchant.base-path` (NOT `merchantAPI`).

## 6. Conventions / hard rules

- **No `@Transactional` on control-plane services.** The only
  `PlatformTransactionManager` drives the **tenant** JPA unit; annotating a
  control service would bind the wrong DB and require a bound tenant. Control
  writes are single autocommit `JdbcTemplate` statements. (Tenant feature
  services SHOULD use `@Transactional`.)
- **No `com.fasterxml.jackson.databind` imports.** Use `tools.jackson.databind.*`
  or avoid Jackson for tiny fixed payloads (see `JwtAuthErrorHandler`, which
  hand-writes its error JSON because it runs in the filter chain, outside MVC).
- **No Lombok.** Use records / plain accessors.
- **Errors:** throw `BusinessException.{notFound,unauthorized,forbidden,conflict,unprocessable}`;
  `GlobalExceptionHandler` renders the `ErrorResponse` envelope. Security-layer
  401/403 are rendered by `JwtAuthErrorHandler`.
- **Flyway owns the schema.** Control schema in `db/migration/control`; each
  tenant feature's tables go in `db/migration/tenant` as `V00X__*.sql`.
- `ControlSchemaInitializer` is `@Profile("dev")` only — in prod the admin
  project owns/migrates `merchie_control`.

## 7. Directory map (current)

```
src/main/java/com/merchie/
  MerchantDashboardApplication.java      @SpringBootApplication at com.merchie (scans api + modules)
  common/error/                          BusinessException, GlobalExceptionHandler
  control/                               CONTROL PLANE (JdbcTemplate, merchie_control)
    ControlDataSourceConfig              @Primary control DataSource + controlJdbcTemplate
    ControlSchemaInitializer             @Profile(dev): Flyway control schema + demo seed
    TenantRegistryService                resolve store→TenantDescriptor (cached, active-checked)
    SecretCipher                         decrypts tenant_datasources.db_password_enc
    MerchantAccount / RefreshToken / TenantDescriptor   domain records
    repository/                          JdbcTemplate @Repository beans (control DB):
      MerchantAccountRepository, RefreshTokenRepository,
      PasswordResetTokenRepository, TenantRegistryRepository
  multitenancy/                          TENANT PLANE (Hibernate DATABASE multi-tenancy)
    TenantContext                        thread-local current tenant
    TenantIdentifierResolver             reads TenantContext for Hibernate
    TenantConnectionProvider             hands Hibernate the tenant's connection
    TenantDataSourceProvider             lazy per-tenant Hikari pool + Flyway on first connect
  config/JpaMultiTenancyConfig           tenant EMF + JpaTransactionManager, scans com.merchie.modules
  security/                              JwtService, JwtAuthenticationFilter, SecurityConfig,
                                         JwtAuthErrorHandler, SecurityUtils, AuthenticatedMerchant
  modules/auth/                          IMPLEMENTED feature: service/AuthService, web/AuthApiDelegateImpl
src/main/resources/
  application.yaml                       control datasource, jwt, base-path, flyway disabled
  db/migration/control/V1__control_schema.sql
openapi/                                 split contract (10 feature files + common + merchant-api root)
docs/                                    PROGRESS.md (live), PLAN-02.md (reference); PLAN-01/SRS = stale
```

## 8. Implementation status (summary — details in `docs/PROGRESS.md`)

- ✅ **Infrastructure:** control plane, tenant multi-tenancy wiring, JPA config.
- ✅ **Auth + Security slice** (runtime-verified end to end): login, `/auth/me`,
  refresh, logout (+ revocation), forgot/reset password; stateless JWT security
  chain; control schema + dev seed.
- ✅ **Feature modules** (`com.merchie.modules.*`, all `test-compile`-clean on JDK
  25, **not yet runtime-verified** against a tenant DB): **Products** (`V1`),
  **Customers** (`V2`), **Collections** (`V3`), **Discounts** (`V4`), **Orders**
  (`V5`), **Media** (`V6`), **Settings** (`V7`), **Builder** (`V8`; builder pages
  + theme + store pages + navigation). Each follows the
  entity→repo→mapper→service→delegate recipe (§9). Cross-module wiring:
  `ProductService.list` `collectionId` filter → `CollectionProductRepository`;
  Customers `GET /{id}/orders` → `OrderService.listByCustomer`. jsonb columns
  (Collections `rules`, Orders addresses, Discounts `targetIds`, Media `variants`,
  Settings address/shipping/tax, Builder sections + nav items) use
  `@JdbcTypeCode(SqlTypes.JSON)`. Next: **Phase 9 Analytics** (last roadmap item).
- ✅ **Infra services** (`com.merchie.{storage,email,content,csv}`), all with dev
  implementations swappable in prod:
  - `StorageService`/`LocalStorageService` — per-tenant filesystem writes + static
    serving (GET `/uploads/**` permitted in `SecurityConfig`); backs Media,
    Products images, Settings logo.
  - `EmailService`/`LoggingEmailService` (logs) — Auth forgot/reset (no longer just
    a token log), Orders `notifyCustomer` (fulfill/refund/cancel) + resend-confirmation.
  - `AiContentService`/`TemplateAiContentService` (deterministic en/ar templates;
    a Claude-backed impl is the prod target) — Products AI description.
  - `csv` (`CsvWriter`/`CsvReader`/`CsvSupport`) — Products import + Products/Orders/
    Customers CSV export.
- **No 501 stubs remain** — every generated endpoint is now implemented.
- ⚠️ The default `contextLoads` test eagerly initializes the control Hikari pool,
  so it currently needs a reachable `merchie_control`.

## 9. Adding a new feature module (reference recipe)

1. Confirm/adjust the contract in `openapi/merchant-<feature>.yaml`; run
   `generate-sources` and read the generated `XxxApiDelegate` + models for exact
   names (don't guess inline-model names).
2. `entity/` — JPA `@Entity` for each tenant table.
3. `db/migration/tenant/V00X__<feature>.sql` — the tables (Flyway, tenant DB).
4. `repository/` — Spring Data JPA interfaces (discovered via
   `@EnableJpaRepositories("com.merchie.modules")`).
5. `mapper/` — `@Component` entity ⇄ generated DTO.
6. `service/` — `@Service`, `@Transactional` for tenant work; throw
   `BusinessException` for rule/lookup failures.
7. `web/XxxApiDelegateImpl` — `@Service implements XxxApiDelegate`; thin mapping.
   Get the caller via `SecurityUtils.require()`.
8. Build (`test-compile`) → run with dev profile → smoke-test the endpoints.

## 10. Progress tracking

**At the end of every task, update `docs/PROGRESS.md`:** move the just-finished
item into the log with the date, refresh the "Current state" pointers, and set
the next concrete step. That file is the handoff between sessions — keep it
truthful (note what was NOT verified). Also update `~/.claude` memory when a
durable, non-obvious fact changes.
