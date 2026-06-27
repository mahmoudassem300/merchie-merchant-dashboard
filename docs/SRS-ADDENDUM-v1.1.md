# SRS Addendum v1.1 — Architecture Clarifications

## Applies To
SRS v1.0.0 — Sections 2.3 and 2.5
This document supersedes those sections only.
All other SRS sections remain unchanged.

## Changes Made
1. Multi-tenancy model updated: schema-per-tenant → database-per-tenant
2. Infrastructure model formally documented
3. On-premises deployment explicitly deferred to future consideration

---

## Section 2.3 — Multi-Tenancy Architecture (Updated)

### 2.3.1 Chosen Model: Database-per-Tenant

Each merchant tenant gets their own completely separate PostgreSQL database.
A shared database (`platform_db`) holds all global platform data.

**Why database-per-tenant over schema-per-tenant:**

Schema-per-tenant shares one database and separates data using PostgreSQL
schemas. While functional, it carries a risk: if the application's schema
context (`search_path`) is misconfigured, queries can silently run against
the wrong merchant's data. This risk is acceptable in many SaaS products
but is eliminated entirely by database-per-tenant.

With database-per-tenant, a misconfigured connection simply fails to connect
— it cannot accidentally serve another merchant's data. The isolation is
enforced by the database engine, not by application logic.

Additional benefits:
- Backup and restore per merchant is a simple database dump/restore
- Deleting a cancelled merchant is a single `DROP DATABASE` command
- Database-level corruption on one tenant cannot affect any other
- Permission model is cleaner — application credentials can be scoped
  per database if needed in the future

### 2.3.2 Tenant Identification

Tenants are identified by subdomain. Every subdomain maps to a tenant slug,
which maps to a database name.

```
topsneakers.merchie.com  →  slug: topsneakers  →  db: topsneakers_db
ultimatetops.merchie.com →  slug: ultimatetops →  db: ultimatetops_db
```

**Naming rules:**
- Slug: lowercase letters, numbers, hyphens only (`^[a-z0-9-]+$`)
- Database name: slug with hyphens replaced by underscores + `_db` suffix
- Example: slug `top-sneakers` → database `top_sneakers_db`

**Resolution on every request:**
The API reads the tenant slug from the JWT token on every authenticated
request. It looks up the tenant status and database name from Redis cache
(fast, ~1ms). If not cached, it queries `platform_db` and caches the result.
It then opens a connection to the merchant's dedicated database for the
duration of that request.

### 2.3.3 Tenant Lifecycle States

No change from SRS v1.0.0. States remain:
`pending → active → grace_period → suspended → cancelled → archived`

The suspension mechanism is Redis-based: when a merchant's status changes,
the cache entry is invalidated. The next request re-reads from `platform_db`
and receives the new status. A suspended merchant's API calls receive HTTP 503
within seconds of the status change — no deployment or restart required.

### 2.3.4 Database Structure

```
PostgreSQL Server
│
├── platform_db  (global — one database)
│   Contains: tenants, plans, feature_flags, admin_users,
│             payments, renewal_requests, leads, audit_log,
│             announcements, refresh_tokens
│
├── topsneakers_db  (merchant 1 — isolated)
│   Contains: merchant_users, store_settings, products,
│             orders, customers, discounts, media, pages...
│
├── ultimatetops_db  (merchant 2 — isolated)
│   Contains: same table structure, completely separate data
│
└── [merchant_slug]_db  (created on merchant onboarding)
```

---

## Section 2.5 — Operating Environment (Updated)

### 2.5.1 Deployment Model

The platform runs on a single VPS or dedicated server.
One deployment serves all merchants.

```
Single Server
│
├── Nginx          — reverse proxy, SSL termination, static file serving
├── Spring Boot    — one API instance (handles all merchants)
├── Angular apps   — four apps built as static files, served by Nginx
│   ├── Marketing website    (merchie.com)
│   ├── Merchant dashboard   (dashboard.merchie.com)
│   ├── Super admin panel    (admin.merchie.com)
│   └── Storefront engine    (*.merchie.com)
├── PostgreSQL     — one server, platform_db + one DB per merchant
└── Redis          — tenant status cache, sessions
```

**Key point on Angular apps:** Angular applications are compiled to static
HTML, JavaScript, and CSS files at build time. Nginx serves these files
directly with zero runtime overhead. Adding a new merchant does not increase
memory usage for the frontend layer at all.

### 2.5.2 DNS Configuration

A wildcard DNS record means every merchant subdomain is handled
automatically — no DNS change is needed when onboarding a new merchant.

```
DNS Records (set once, never changed per merchant)
merchie.com      A  →  server IP
*.merchie.com    A  →  server IP
```

When a merchant with slug `newstore` is created, their storefront is
immediately accessible at `newstore.merchie.com` without any DNS or
infrastructure change.

### 2.5.3 SSL Certificate

A single wildcard SSL certificate (`*.merchie.com`) covers all merchant
subdomains. Issued via Let's Encrypt with automatic renewal. One certificate
covers unlimited merchant subdomains.

### 2.5.4 Minimum Server Specifications

| Merchants | Recommended RAM | Storage |
|---|---|---|
| 1–20 | 4GB | 50GB SSD |
| 20–50 | 8GB | 100GB SSD |
| 50–100 | 16GB | 200GB SSD |
| 100+ | 32GB+ or scale horizontally | 500GB+ SSD |

### 2.5.5 Architecture Decisions

**Single API instance for all merchants:**
One Spring Boot API instance serves all merchants. Data isolation is
guaranteed at the database level (separate databases). Application-level
isolation is provided by circuit breakers, per-tenant rate limiting, and
request timeouts. One instance uses ~512MB RAM versus ~512MB per merchant
for dedicated instances — the single-instance model is the only economically
viable approach at early scale.

Dedicated API instances per merchant may be offered as a future premium
enterprise tier for merchants requiring contractual SLA guarantees.

---

## Section 2.6 — Deferred Features (Updated)

The following was discussed and formally deferred:

**On-Premises Deployment Model**
An on-premises (self-hosted) deployment option was considered, where merchants
would receive a one-time license to install and run the platform on their own
servers. This model has clear business value in the MENA market (data
residency concerns, enterprise IT policies).

This feature is deferred to a future phase with no scheduled date.
When revisited, the implementation approach would be: one codebase with a
`deployment-mode` configuration flag (`saas` vs `onprem`) that disables
multi-tenancy and enables license key validation. No architectural changes
to the current SaaS implementation are required to support this future
addition — the clean configuration-driven design accommodates it.
