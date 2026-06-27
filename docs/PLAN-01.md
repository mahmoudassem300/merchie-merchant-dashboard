# PLAN-01 — OpenAPI Specification

## Context
- Backend repo: `platform-api`
- All API contracts are defined in YAML first. Code is generated from these specs.
- Never write a controller or DTO manually. Define it here first, then generate.
- Reference: SDD Section 4 (OpenAPI Addendum), SDD Section 7 (API Reference)

## Prerequisites
- Empty `platform-api` repository exists
- No code written yet

## Goal
Create the complete OpenAPI specification folder structure and all YAML files
that will be used by `openapi-generator-maven-plugin` to generate:
1. Spring Boot controller interfaces + delegate interfaces (Java)
2. All request/response model classes (Java)
3. Angular TypeScript HTTP services + models (TypeScript) — used in Phase 2

---

## Step 1 — Create the folder structure

Create exactly this folder tree inside the repo root:

```
platform-api/
└── openapi/
    ├── specs/
    │   └── platform-api.yaml
    ├── paths/
    │   ├── auth.yaml
    │   ├── admin-tenants.yaml
    │   ├── admin-billing.yaml
    │   ├── admin-plans.yaml
    │   ├── admin-leads.yaml
    │   ├── admin-analytics.yaml
    │   ├── merchant-analytics.yaml
    │   ├── merchant-products.yaml
    │   ├── merchant-collections.yaml
    │   ├── merchant-orders.yaml
    │   ├── merchant-customers.yaml
    │   ├── merchant-discounts.yaml
    │   ├── merchant-media.yaml
    │   ├── merchant-settings.yaml
    │   ├── merchant-builder.yaml
    │   ├── merchant-subscription.yaml
    │   └── public.yaml
    └── components/
        ├── schemas/
        │   ├── common.yaml
        │   ├── auth.yaml
        │   ├── tenant.yaml
        │   ├── plan.yaml
        │   ├── billing.yaml
        │   ├── lead.yaml
        │   ├── product.yaml
        │   ├── collection.yaml
        │   ├── order.yaml
        │   ├── customer.yaml
        │   ├── discount.yaml
        │   ├── media.yaml
        │   ├── settings.yaml
        │   └── builder.yaml
        ├── parameters/
        │   └── common.yaml
        └── responses/
            └── common.yaml
```

---

## Step 2 — Create `openapi/specs/platform-api.yaml`

This is the root file. The generator points to this file.

```yaml
openapi: "3.0.3"

info:
  title: Platform API
  description: SaaS E-Commerce Platform — Phase 1 (Merchant Dashboard)
  version: "1.0.0"
  contact:
    name: Platform Team

servers:
  - url: http://localhost:8080/api/v1
    description: Local development
  - url: https://api.yourplatform.com/api/v1
    description: Production

security:
  - BearerAuth: []

components:
  securitySchemes:
    BearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

tags:
  - name: Auth
    description: Authentication — login, refresh, logout, password reset
  - name: Admin - Tenants
    description: Super admin tenant management
  - name: Admin - Billing
    description: Super admin billing and renewal management
  - name: Admin - Plans
    description: Plan definitions and feature flag management
  - name: Admin - Leads
    description: Contact form lead management
  - name: Admin - Analytics
    description: Platform-level analytics
  - name: Merchant - Analytics
    description: Merchant dashboard analytics
  - name: Merchant - Products
    description: Product catalog management
  - name: Merchant - Collections
    description: Collection and category management
  - name: Merchant - Orders
    description: Order management and fulfillment
  - name: Merchant - Customers
    description: Customer profile management
  - name: Merchant - Discounts
    description: Discount code management
  - name: Merchant - Media
    description: Media library and file uploads
  - name: Merchant - Settings
    description: Store settings and configuration
  - name: Merchant - Builder
    description: Page builder and theme management
  - name: Merchant - Subscription
    description: Merchant subscription and billing view
  - name: Public
    description: Public endpoints — no authentication required

paths:
  # ── Auth ──────────────────────────────────────────────────────────
  /auth/admin/login:
    $ref: '../paths/auth.yaml#/paths/~1auth~1admin~1login'
  /auth/merchant/login:
    $ref: '../paths/auth.yaml#/paths/~1auth~1merchant~1login'
  /auth/refresh:
    $ref: '../paths/auth.yaml#/paths/~1auth~1refresh'
  /auth/logout:
    $ref: '../paths/auth.yaml#/paths/~1auth~1logout'
  /auth/forgot-password:
    $ref: '../paths/auth.yaml#/paths/~1auth~1forgot-password'
  /auth/reset-password:
    $ref: '../paths/auth.yaml#/paths/~1auth~1reset-password'
  /auth/me:
    $ref: '../paths/auth.yaml#/paths/~1auth~1me'

  # ── Admin - Tenants ───────────────────────────────────────────────
  /admin/tenants:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants'
  /admin/tenants/{id}:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}'
  /admin/tenants/{id}/activate:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}~1activate'
  /admin/tenants/{id}/suspend:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}~1suspend'
  /admin/tenants/{id}/grace-period:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}~1grace-period'
  /admin/tenants/{id}/cancel:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}~1cancel'
  /admin/tenants/{id}/impersonate:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1{id}~1impersonate'
  /admin/tenants/expiring:
    $ref: '../paths/admin-tenants.yaml#/paths/~1admin~1tenants~1expiring'

  # ── Admin - Billing ───────────────────────────────────────────────
  /admin/billing/payments:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1payments'
  /admin/billing/payments/{id}/confirm:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1payments~1{id}~1confirm'
  /admin/billing/renewal-requests:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1renewal-requests'
  /admin/billing/renewal-requests/{id}/confirm:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1renewal-requests~1{id}~1confirm'
  /admin/billing/renewal-requests/{id}/reject:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1renewal-requests~1{id}~1reject'
  /admin/billing/tenants/{id}/extend:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1tenants~1{id}~1extend'
  /admin/billing/revenue:
    $ref: '../paths/admin-billing.yaml#/paths/~1admin~1billing~1revenue'

  # ── Admin - Plans ─────────────────────────────────────────────────
  /admin/plans:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1plans'
  /admin/plans/{id}:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1plans~1{id}'
  /admin/plans/{id}/archive:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1plans~1{id}~1archive'
  /admin/plans/{id}/features:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1plans~1{id}~1features'
  /admin/feature-flags:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1feature-flags'
  /admin/tenants/{id}/feature-overrides:
    $ref: '../paths/admin-plans.yaml#/paths/~1admin~1tenants~1{id}~1feature-overrides'

  # ── Admin - Leads ─────────────────────────────────────────────────
  /admin/leads:
    $ref: '../paths/admin-leads.yaml#/paths/~1admin~1leads'
  /admin/leads/{id}:
    $ref: '../paths/admin-leads.yaml#/paths/~1admin~1leads~1{id}'
  /admin/leads/{id}/convert:
    $ref: '../paths/admin-leads.yaml#/paths/~1admin~1leads~1{id}~1convert'

  # ── Admin - Analytics ─────────────────────────────────────────────
  /admin/analytics/overview:
    $ref: '../paths/admin-analytics.yaml#/paths/~1admin~1analytics~1overview'
  /admin/audit-log:
    $ref: '../paths/admin-analytics.yaml#/paths/~1admin~1audit-log'
  /admin/announcements:
    $ref: '../paths/admin-analytics.yaml#/paths/~1admin~1announcements'
  /admin/announcements/{id}:
    $ref: '../paths/admin-analytics.yaml#/paths/~1admin~1announcements~1{id}'

  # ── Merchant - Analytics ──────────────────────────────────────────
  /merchant/analytics/overview:
    $ref: '../paths/merchant-analytics.yaml#/paths/~1merchant~1analytics~1overview'
  /merchant/analytics/revenue:
    $ref: '../paths/merchant-analytics.yaml#/paths/~1merchant~1analytics~1revenue'
  /merchant/analytics/top-products:
    $ref: '../paths/merchant-analytics.yaml#/paths/~1merchant~1analytics~1top-products'
  /merchant/analytics/recent-orders:
    $ref: '../paths/merchant-analytics.yaml#/paths/~1merchant~1analytics~1recent-orders'
  /merchant/announcements:
    $ref: '../paths/merchant-analytics.yaml#/paths/~1merchant~1announcements'

  # ── Merchant - Products ───────────────────────────────────────────
  /merchant/products:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products'
  /merchant/products/{id}:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}'
  /merchant/products/bulk:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1bulk'
  /merchant/products/{id}/variants:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1variants'
  /merchant/products/{id}/variants/{variantId}:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1variants~1{variantId}'
  /merchant/products/{id}/images:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1images'
  /merchant/products/{id}/images/{imageId}:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1images~1{imageId}'
  /merchant/products/{id}/images/reorder:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1images~1reorder'
  /merchant/products/{id}/ai/description:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1{id}~1ai~1description'
  /merchant/products/import:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1import'
  /merchant/products/export:
    $ref: '../paths/merchant-products.yaml#/paths/~1merchant~1products~1export'

  # ── Merchant - Collections ────────────────────────────────────────
  /merchant/collections:
    $ref: '../paths/merchant-collections.yaml#/paths/~1merchant~1collections'
  /merchant/collections/{id}:
    $ref: '../paths/merchant-collections.yaml#/paths/~1merchant~1collections~1{id}'
  /merchant/collections/{id}/products:
    $ref: '../paths/merchant-collections.yaml#/paths/~1merchant~1collections~1{id}~1products'
  /merchant/collections/{id}/products/{productId}:
    $ref: '../paths/merchant-collections.yaml#/paths/~1merchant~1collections~1{id}~1products~1{productId}'
  /merchant/collections/{id}/products/reorder:
    $ref: '../paths/merchant-collections.yaml#/paths/~1merchant~1collections~1{id}~1products~1reorder'

  # ── Merchant - Orders ─────────────────────────────────────────────
  /merchant/orders:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders'
  /merchant/orders/{id}:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}'
  /merchant/orders/{id}/fulfill:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}~1fulfill'
  /merchant/orders/{id}/refund:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}~1refund'
  /merchant/orders/{id}/cancel:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}~1cancel'
  /merchant/orders/{id}/notes:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}~1notes'
  /merchant/orders/{id}/resend-confirmation:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1{id}~1resend-confirmation'
  /merchant/orders/export:
    $ref: '../paths/merchant-orders.yaml#/paths/~1merchant~1orders~1export'

  # ── Merchant - Customers ──────────────────────────────────────────
  /merchant/customers:
    $ref: '../paths/merchant-customers.yaml#/paths/~1merchant~1customers'
  /merchant/customers/{id}:
    $ref: '../paths/merchant-customers.yaml#/paths/~1merchant~1customers~1{id}'
  /merchant/customers/{id}/orders:
    $ref: '../paths/merchant-customers.yaml#/paths/~1merchant~1customers~1{id}~1orders'
  /merchant/customers/export:
    $ref: '../paths/merchant-customers.yaml#/paths/~1merchant~1customers~1export'

  # ── Merchant - Discounts ──────────────────────────────────────────
  /merchant/discounts:
    $ref: '../paths/merchant-discounts.yaml#/paths/~1merchant~1discounts'
  /merchant/discounts/{id}:
    $ref: '../paths/merchant-discounts.yaml#/paths/~1merchant~1discounts~1{id}'
  /merchant/discounts/{id}/deactivate:
    $ref: '../paths/merchant-discounts.yaml#/paths/~1merchant~1discounts~1{id}~1deactivate'
  /merchant/discounts/generate:
    $ref: '../paths/merchant-discounts.yaml#/paths/~1merchant~1discounts~1generate'

  # ── Merchant - Media ──────────────────────────────────────────────
  /merchant/media/upload:
    $ref: '../paths/merchant-media.yaml#/paths/~1merchant~1media~1upload'
  /merchant/media:
    $ref: '../paths/merchant-media.yaml#/paths/~1merchant~1media'
  /merchant/media/{id}:
    $ref: '../paths/merchant-media.yaml#/paths/~1merchant~1media~1{id}'

  # ── Merchant - Settings ───────────────────────────────────────────
  /merchant/settings:
    $ref: '../paths/merchant-settings.yaml#/paths/~1merchant~1settings'
  /merchant/settings/general:
    $ref: '../paths/merchant-settings.yaml#/paths/~1merchant~1settings~1general'
  /merchant/settings/shipping:
    $ref: '../paths/merchant-settings.yaml#/paths/~1merchant~1settings~1shipping'
  /merchant/settings/tax:
    $ref: '../paths/merchant-settings.yaml#/paths/~1merchant~1settings~1tax'
  /merchant/settings/logo:
    $ref: '../paths/merchant-settings.yaml#/paths/~1merchant~1settings~1logo'

  # ── Merchant - Builder ────────────────────────────────────────────
  /merchant/builder/pages:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1builder~1pages'
  /merchant/builder/pages/{slug}:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1builder~1pages~1{slug}'
  /merchant/theme:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1theme'
  /merchant/pages:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1pages'
  /merchant/pages/{id}:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1pages~1{id}'
  /merchant/navigation:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1navigation'
  /merchant/navigation/{handle}:
    $ref: '../paths/merchant-builder.yaml#/paths/~1merchant~1navigation~1{handle}'

  # ── Merchant - Subscription ───────────────────────────────────────
  /merchant/subscription:
    $ref: '../paths/merchant-subscription.yaml#/paths/~1merchant~1subscription'
  /merchant/subscription/history:
    $ref: '../paths/merchant-subscription.yaml#/paths/~1merchant~1subscription~1history'
  /merchant/subscription/renewal-request:
    $ref: '../paths/merchant-subscription.yaml#/paths/~1merchant~1subscription~1renewal-request'
  /merchant/subscription/features:
    $ref: '../paths/merchant-subscription.yaml#/paths/~1merchant~1subscription~1features'

  # ── Public ────────────────────────────────────────────────────────
  /public/leads:
    $ref: '../paths/public.yaml#/paths/~1public~1leads'
  /public/plans:
    $ref: '../paths/public.yaml#/paths/~1public~1plans'
```

---

## Step 3 — Create `openapi/components/parameters/common.yaml`

```yaml
components:
  parameters:

    PageParam:
      name: page
      in: query
      required: false
      schema:
        type: integer
        minimum: 0
        default: 0
      description: Zero-based page number

    SizeParam:
      name: size
      in: query
      required: false
      schema:
        type: integer
        minimum: 1
        maximum: 100
        default: 20
      description: Items per page (max 100)

    SortByParam:
      name: sortBy
      in: query
      required: false
      schema:
        type: string
      description: Field name to sort by

    SortDirParam:
      name: sortDir
      in: query
      required: false
      schema:
        type: string
        enum: [asc, desc]
        default: desc

    SearchParam:
      name: search
      in: query
      required: false
      schema:
        type: string
        maxLength: 200
      description: Full-text search query

    IdPathParam:
      name: id
      in: path
      required: true
      schema:
        type: string
        format: uuid

    SlugPathParam:
      name: slug
      in: path
      required: true
      schema:
        type: string

    HandlePathParam:
      name: handle
      in: path
      required: true
      schema:
        type: string
```

---

## Step 4 — Create `openapi/components/responses/common.yaml`

```yaml
components:
  responses:

    Unauthorized:
      description: Missing or invalid JWT token
      content:
        application/json:
          schema:
            $ref: '../schemas/common.yaml#/components/schemas/ErrorResponse'

    Forbidden:
      description: Authenticated but insufficient permissions
      content:
        application/json:
          schema:
            $ref: '../schemas/common.yaml#/components/schemas/ErrorResponse'

    NotFound:
      description: Resource not found
      content:
        application/json:
          schema:
            $ref: '../schemas/common.yaml#/components/schemas/ErrorResponse'

    UnprocessableEntity:
      description: Business rule violation or validation failure
      content:
        application/json:
          schema:
            $ref: '../schemas/common.yaml#/components/schemas/ValidationErrorResponse'

    InternalServerError:
      description: Unexpected server error
      content:
        application/json:
          schema:
            $ref: '../schemas/common.yaml#/components/schemas/ErrorResponse'

    NoContent:
      description: Operation successful, no content returned
```

---

## Step 5 — Create `openapi/components/schemas/common.yaml`

```yaml
components:
  schemas:

    # ── Standard response envelope ────────────────────────────────────
    ApiResponse:
      type: object
      required: [success, timestamp]
      properties:
        success:
          type: boolean
        message:
          type: string
        timestamp:
          type: string
          format: date-time

    ErrorResponse:
      type: object
      required: [success, error, timestamp]
      properties:
        success:
          type: boolean
          default: false
        error:
          $ref: '#/components/schemas/ApiError'
        timestamp:
          type: string
          format: date-time

    ApiError:
      type: object
      required: [code, message]
      properties:
        code:
          type: string
        message:
          type: string
        details:
          type: object
          additionalProperties:
            type: string

    ValidationErrorResponse:
      allOf:
        - $ref: '#/components/schemas/ErrorResponse'
      description: 422 with per-field validation errors in details

    # ── Pagination ────────────────────────────────────────────────────
    PageMeta:
      type: object
      required: [totalItems, totalPages, currentPage, pageSize, hasNext, hasPrevious]
      properties:
        totalItems:
          type: integer
          format: int64
        totalPages:
          type: integer
        currentPage:
          type: integer
        pageSize:
          type: integer
        hasNext:
          type: boolean
        hasPrevious:
          type: boolean

    # ── Shared value types ────────────────────────────────────────────
    SortDirection:
      type: string
      enum: [asc, desc]
      default: desc

    UuidValue:
      type: string
      format: uuid

    MoneyAmount:
      type: number
      format: double
      minimum: 0
      description: Monetary amount — always in the store's configured currency

    Address:
      type: object
      properties:
        firstName:
          type: string
        lastName:
          type: string
        address1:
          type: string
        address2:
          type: string
        city:
          type: string
        country:
          type: string
        countryCode:
          type: string
          maxLength: 2
        postalCode:
          type: string
        phone:
          type: string
```

---

## Step 6 — Create `openapi/components/schemas/auth.yaml`

```yaml
components:
  schemas:

    AdminLoginRequest:
      type: object
      required: [email, password]
      properties:
        email:
          type: string
          format: email
        password:
          type: string
          minLength: 8

    MerchantLoginRequest:
      type: object
      required: [email, password, storeSlug]
      properties:
        email:
          type: string
          format: email
        password:
          type: string
          minLength: 8
        storeSlug:
          type: string

    RefreshTokenRequest:
      type: object
      required: [refreshToken]
      properties:
        refreshToken:
          type: string

    LogoutRequest:
      type: object
      required: [refreshToken]
      properties:
        refreshToken:
          type: string

    ForgotPasswordRequest:
      type: object
      required: [email, userType]
      properties:
        email:
          type: string
          format: email
        userType:
          type: string
          enum: [ADMIN, MERCHANT]
        storeSlug:
          type: string
          description: Required when userType is MERCHANT

    ResetPasswordRequest:
      type: object
      required: [token, newPassword]
      properties:
        token:
          type: string
        newPassword:
          type: string
          minLength: 8

    AdminLoginResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            accessToken:
              type: string
            refreshToken:
              type: string
            user:
              $ref: '#/components/schemas/AdminProfile'

    MerchantLoginResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            accessToken:
              type: string
            refreshToken:
              type: string
            user:
              $ref: '#/components/schemas/MerchantProfile'
            store:
              $ref: '#/components/schemas/StoreBasicInfo'

    RefreshTokenResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            accessToken:
              type: string

    AdminProfile:
      type: object
      properties:
        id:
          type: string
          format: uuid
        email:
          type: string
        fullName:
          type: string
        role:
          type: string
          enum: [ADMIN]

    MerchantProfile:
      type: object
      properties:
        id:
          type: string
          format: uuid
        email:
          type: string
        fullName:
          type: string
        role:
          type: string
          enum: [OWNER, STAFF]
        storeSlug:
          type: string

    StoreBasicInfo:
      type: object
      properties:
        slug:
          type: string
        name:
          type: string
        status:
          type: string
        plan:
          type: string
        renewalDate:
          type: string
          format: date
        daysUntilRenewal:
          type: integer
```

---

## Step 7 — Create `openapi/components/schemas/tenant.yaml`

```yaml
components:
  schemas:

    TenantStatus:
      type: string
      enum: [pending, active, grace_period, suspended, cancelled, archived]

    CreateTenantRequest:
      type: object
      required: [name, slug, contactEmail, planId]
      properties:
        name:
          type: string
          maxLength: 255
        slug:
          type: string
          maxLength: 100
          pattern: '^[a-z0-9-]+$'
          description: Lowercase letters, numbers, hyphens only. Used as subdomain.
        contactName:
          type: string
          maxLength: 255
        contactEmail:
          type: string
          format: email
        contactPhone:
          type: string
          maxLength: 50
        planId:
          type: string
          format: uuid
        notes:
          type: string

    UpdateTenantRequest:
      type: object
      properties:
        name:
          type: string
          maxLength: 255
        contactName:
          type: string
        contactEmail:
          type: string
          format: email
        contactPhone:
          type: string
        planId:
          type: string
          format: uuid
        notes:
          type: string

    TenantSummary:
      type: object
      properties:
        id:
          type: string
          format: uuid
        slug:
          type: string
        name:
          type: string
        status:
          $ref: '#/components/schemas/TenantStatus'
        planName:
          type: string
        planSlug:
          type: string
        renewalDate:
          type: string
          format: date
        daysUntilRenewal:
          type: integer
        contactName:
          type: string
        contactEmail:
          type: string
        contactPhone:
          type: string
        mrrEgp:
          type: number
          format: double
        createdAt:
          type: string
          format: date-time

    TenantDetail:
      allOf:
        - $ref: '#/components/schemas/TenantSummary'
      properties:
        schemaName:
          type: string
        subscriptionStart:
          type: string
          format: date
        gracePeriodEnds:
          type: string
          format: date
        notes:
          type: string
        updatedAt:
          type: string
          format: date-time

    TenantListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/TenantSummary'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'

    TenantDetailResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/TenantDetail'

    ImpersonateResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            accessToken:
              type: string
              description: Short-lived token (1 hour) for merchant impersonation
            storeSlug:
              type: string
            dashboardUrl:
              type: string
```

---

## Step 8 — Create `openapi/components/schemas/plan.yaml`

```yaml
components:
  schemas:

    CreatePlanRequest:
      type: object
      required: [name, slug, priceMonthlyEgp]
      properties:
        name:
          type: string
          maxLength: 100
        slug:
          type: string
          maxLength: 100
          pattern: '^[a-z0-9-]+$'
        priceMonthlyEgp:
          type: number
          format: double
          minimum: 0
        priceAnnualEgp:
          type: number
          format: double
        description:
          type: string
        isPublic:
          type: boolean
          default: true
        sortOrder:
          type: integer
          default: 0

    UpdatePlanRequest:
      type: object
      properties:
        name:
          type: string
        priceMonthlyEgp:
          type: number
          format: double
        priceAnnualEgp:
          type: number
          format: double
        description:
          type: string
        isPublic:
          type: boolean
        sortOrder:
          type: integer

    PlanSummary:
      type: object
      properties:
        id:
          type: string
          format: uuid
        name:
          type: string
        slug:
          type: string
        priceMonthlyEgp:
          type: number
          format: double
        priceAnnualEgp:
          type: number
          format: double
        isPublic:
          type: boolean
        isArchived:
          type: boolean
        sortOrder:
          type: integer
        description:
          type: string
        merchantCount:
          type: integer

    PlanDetail:
      allOf:
        - $ref: '#/components/schemas/PlanSummary'
      properties:
        features:
          type: array
          items:
            $ref: '#/components/schemas/PlanFeatureValue'

    PlanFeatureValue:
      type: object
      properties:
        featureFlagId:
          type: string
          format: uuid
        featureFlagKey:
          type: string
        featureFlagName:
          type: string
        value:
          type: string

    SetPlanFeaturesRequest:
      type: object
      required: [features]
      properties:
        features:
          type: array
          items:
            type: object
            required: [featureFlagId, value]
            properties:
              featureFlagId:
                type: string
                format: uuid
              value:
                type: string

    FeatureFlag:
      type: object
      properties:
        id:
          type: string
          format: uuid
        key:
          type: string
        name:
          type: string
        description:
          type: string
        defaultValue:
          type: string

    SetFeatureOverridesRequest:
      type: object
      required: [overrides]
      properties:
        overrides:
          type: array
          items:
            type: object
            required: [featureFlagId, value]
            properties:
              featureFlagId:
                type: string
                format: uuid
              value:
                type: string

    PlanListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: array
          items:
            $ref: '#/components/schemas/PlanSummary'

    PlanDetailResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/PlanDetail'

    FeatureFlagListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: array
          items:
            $ref: '#/components/schemas/FeatureFlag'
```

---

## Step 9 — Create `openapi/components/schemas/billing.yaml`

```yaml
components:
  schemas:

    LogPaymentRequest:
      type: object
      required: [tenantId, amountEgp, paymentDate, method]
      properties:
        tenantId:
          type: string
          format: uuid
        amountEgp:
          type: number
          format: double
          minimum: 0
        paymentDate:
          type: string
          format: date
        method:
          type: string
          enum: [instapay, bank_transfer, fawry, cash, other]
        reference:
          type: string
          maxLength: 500
        screenshotUrl:
          type: string
        notes:
          type: string

    ExtendSubscriptionRequest:
      type: object
      required: [newRenewalDate]
      properties:
        newRenewalDate:
          type: string
          format: date
        note:
          type: string

    RejectRenewalRequest:
      type: object
      required: [reason]
      properties:
        reason:
          type: string

    SubmitRenewalRequest:
      type: object
      required: [paymentMethod]
      properties:
        paymentMethod:
          type: string
          enum: [instapay, bank_transfer, fawry, cash, other]
        reference:
          type: string
          maxLength: 500
        screenshotUrl:
          type: string

    PaymentRecord:
      type: object
      properties:
        id:
          type: string
          format: uuid
        tenantId:
          type: string
          format: uuid
        tenantName:
          type: string
        amountEgp:
          type: number
          format: double
        paymentDate:
          type: string
          format: date
        method:
          type: string
        reference:
          type: string
        screenshotUrl:
          type: string
        confirmedAt:
          type: string
          format: date-time
        notes:
          type: string
        createdAt:
          type: string
          format: date-time

    RenewalRequest:
      type: object
      properties:
        id:
          type: string
          format: uuid
        tenantId:
          type: string
          format: uuid
        tenantName:
          type: string
        planName:
          type: string
        amountEgp:
          type: number
          format: double
        paymentMethod:
          type: string
        reference:
          type: string
        screenshotUrl:
          type: string
        status:
          type: string
          enum: [pending, confirmed, rejected]
        submittedAt:
          type: string
          format: date-time
        reviewedAt:
          type: string
          format: date-time
        rejectionReason:
          type: string

    RevenueOverview:
      type: object
      properties:
        mrrEgp:
          type: number
          format: double
        totalRevenueEgp:
          type: number
          format: double
        byPlan:
          type: array
          items:
            type: object
            properties:
              planName:
                type: string
              merchantCount:
                type: integer
              mrrEgp:
                type: number
                format: double
        monthlyTrend:
          type: array
          items:
            type: object
            properties:
              month:
                type: string
              revenueEgp:
                type: number
                format: double

    SubscriptionInfo:
      type: object
      properties:
        planName:
          type: string
        planSlug:
          type: string
        priceMonthlyEgp:
          type: number
          format: double
        status:
          type: string
        renewalDate:
          type: string
          format: date
        daysUntilRenewal:
          type: integer
        subscriptionStart:
          type: string
          format: date
```

---

## Step 10 — Create `openapi/components/schemas/lead.yaml`

```yaml
components:
  schemas:

    LeadStatus:
      type: string
      enum: [new, contacted, converted, lost]

    CreateLeadRequest:
      type: object
      required: [fullName, email]
      properties:
        fullName:
          type: string
          maxLength: 255
        businessName:
          type: string
          maxLength: 255
        email:
          type: string
          format: email
        phone:
          type: string
          maxLength: 50
        selectedPlan:
          type: string
        message:
          type: string

    UpdateLeadRequest:
      type: object
      properties:
        status:
          $ref: '#/components/schemas/LeadStatus'
        notes:
          type: string

    Lead:
      type: object
      properties:
        id:
          type: string
          format: uuid
        fullName:
          type: string
        businessName:
          type: string
        email:
          type: string
        phone:
          type: string
        selectedPlan:
          type: string
        message:
          type: string
        status:
          $ref: '#/components/schemas/LeadStatus'
        notes:
          type: string
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time

    LeadListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/Lead'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'
```

---

## Step 11 — Create `openapi/components/schemas/product.yaml`

```yaml
components:
  schemas:

    ProductStatus:
      type: string
      enum: [active, draft, archived]

    CreateProductOptionRequest:
      type: object
      required: [name, values]
      properties:
        name:
          type: string
          maxLength: 255
          example: Size
        values:
          type: array
          items:
            type: string
          example: [S, M, L, XL]

    CreateVariantRequest:
      type: object
      required: [price]
      properties:
        title:
          type: string
        price:
          type: number
          format: double
          minimum: 0
        compareAtPrice:
          type: number
          format: double
        cost:
          type: number
          format: double
        sku:
          type: string
          maxLength: 255
        barcode:
          type: string
          maxLength: 255
        trackInventory:
          type: boolean
          default: false
        inventoryQuantity:
          type: integer
          default: 0
        lowStockThreshold:
          type: integer
        weight:
          type: number
          format: double
        weightUnit:
          type: string
          enum: [kg, g, lb, oz]
          default: kg
        option1:
          type: string
        option2:
          type: string
        option3:
          type: string

    CreateProductRequest:
      type: object
      required: [title]
      properties:
        title:
          type: string
          maxLength: 500
        description:
          type: string
          description: Rich text HTML content
        vendor:
          type: string
          maxLength: 255
        productType:
          type: string
          maxLength: 255
        tags:
          type: array
          items:
            type: string
        status:
          $ref: '#/components/schemas/ProductStatus'
        seoTitle:
          type: string
          maxLength: 255
        seoDescription:
          type: string
          maxLength: 500
        publishedAt:
          type: string
          format: date-time
        options:
          type: array
          items:
            $ref: '#/components/schemas/CreateProductOptionRequest'
        variants:
          type: array
          items:
            $ref: '#/components/schemas/CreateVariantRequest'

    UpdateProductRequest:
      type: object
      properties:
        title:
          type: string
          maxLength: 500
        description:
          type: string
        vendor:
          type: string
        productType:
          type: string
        tags:
          type: array
          items:
            type: string
        status:
          $ref: '#/components/schemas/ProductStatus'
        seoTitle:
          type: string
        seoDescription:
          type: string
        publishedAt:
          type: string
          format: date-time

    ProductBulkActionRequest:
      type: object
      required: [ids, action]
      properties:
        ids:
          type: array
          items:
            type: string
            format: uuid
          minItems: 1
        action:
          type: string
          enum: [activate, draft, archive, delete]

    ProductOption:
      type: object
      properties:
        id:
          type: string
          format: uuid
        name:
          type: string
        position:
          type: integer
        values:
          type: array
          items:
            type: string

    ProductVariant:
      type: object
      properties:
        id:
          type: string
          format: uuid
        title:
          type: string
        price:
          type: number
          format: double
        compareAtPrice:
          type: number
          format: double
        cost:
          type: number
          format: double
        sku:
          type: string
        barcode:
          type: string
        trackInventory:
          type: boolean
        inventoryQuantity:
          type: integer
        lowStockThreshold:
          type: integer
        weight:
          type: number
          format: double
        weightUnit:
          type: string
        option1:
          type: string
        option2:
          type: string
        option3:
          type: string
        position:
          type: integer

    ProductImage:
      type: object
      properties:
        id:
          type: string
          format: uuid
        url:
          type: string
        alt:
          type: string
        position:
          type: integer

    ProductSummary:
      type: object
      properties:
        id:
          type: string
          format: uuid
        title:
          type: string
        slug:
          type: string
        status:
          $ref: '#/components/schemas/ProductStatus'
        vendor:
          type: string
        productType:
          type: string
        tags:
          type: array
          items:
            type: string
        primaryImageUrl:
          type: string
        variantCount:
          type: integer
        minPrice:
          type: number
          format: double
        maxPrice:
          type: number
          format: double
        totalInventory:
          type: integer
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time

    ProductDetail:
      allOf:
        - $ref: '#/components/schemas/ProductSummary'
      properties:
        description:
          type: string
        seoTitle:
          type: string
        seoDescription:
          type: string
        publishedAt:
          type: string
          format: date-time
        options:
          type: array
          items:
            $ref: '#/components/schemas/ProductOption'
        variants:
          type: array
          items:
            $ref: '#/components/schemas/ProductVariant'
        images:
          type: array
          items:
            $ref: '#/components/schemas/ProductImage'

    ReorderImagesRequest:
      type: object
      required: [imageIds]
      properties:
        imageIds:
          type: array
          items:
            type: string
            format: uuid

    GenerateDescriptionRequest:
      type: object
      required: [language]
      properties:
        language:
          type: string
          enum: [en, ar]
          default: en

    GenerateDescriptionResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            description:
              type: string
            language:
              type: string

    ProductListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/ProductSummary'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'

    ProductDetailResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/ProductDetail'

    ProductResponse:
      type: object
      properties:
        success:
          type: boolean
        message:
          type: string
        data:
          $ref: '#/components/schemas/ProductSummary'
```

---

## Step 12 — Create `openapi/components/schemas/order.yaml`

```yaml
components:
  schemas:

    OrderStatus:
      type: string
      enum: [open, closed, cancelled]

    FinancialStatus:
      type: string
      enum: [pending, paid, refunded, partially_refunded, cancelled]

    FulfillmentStatus:
      type: string
      enum: [unfulfilled, partial, fulfilled]

    FulfillOrderRequest:
      type: object
      required: [notifyCustomer]
      properties:
        trackingNumber:
          type: string
        trackingCompany:
          type: string
        trackingUrl:
          type: string
        notifyCustomer:
          type: boolean
          default: true

    RefundOrderRequest:
      type: object
      required: [amount, reason]
      properties:
        amount:
          type: number
          format: double
          minimum: 0
        reason:
          type: string
          enum: [customer_request, fraud, inventory, other]
        restock:
          type: boolean
          default: false
        notifyCustomer:
          type: boolean
          default: true
        notes:
          type: string

    CancelOrderRequest:
      type: object
      required: [reason]
      properties:
        reason:
          type: string
          enum: [customer_request, fraud, inventory, declined, other]
        restock:
          type: boolean
          default: false
        notifyCustomer:
          type: boolean
          default: true

    AddOrderNoteRequest:
      type: object
      required: [message]
      properties:
        message:
          type: string
        isVisibleToCustomer:
          type: boolean
          default: false

    OrderLineItem:
      type: object
      properties:
        id:
          type: string
          format: uuid
        productId:
          type: string
          format: uuid
        variantId:
          type: string
          format: uuid
        title:
          type: string
        variantTitle:
          type: string
        sku:
          type: string
        quantity:
          type: integer
        price:
          type: number
          format: double
        discountAmount:
          type: number
          format: double
        total:
          type: number
          format: double
        imageUrl:
          type: string

    OrderTimelineEntry:
      type: object
      properties:
        id:
          type: string
          format: uuid
        message:
          type: string
        type:
          type: string
        isVisibleToCustomer:
          type: boolean
        createdBy:
          type: string
        createdAt:
          type: string
          format: date-time

    OrderSummary:
      type: object
      properties:
        id:
          type: string
          format: uuid
        orderNumber:
          type: integer
        email:
          type: string
        status:
          $ref: '#/components/schemas/OrderStatus'
        financialStatus:
          $ref: '#/components/schemas/FinancialStatus'
        fulfillmentStatus:
          $ref: '#/components/schemas/FulfillmentStatus'
        currency:
          type: string
        total:
          type: number
          format: double
        itemCount:
          type: integer
        customerName:
          type: string
        createdAt:
          type: string
          format: date-time

    OrderDetail:
      allOf:
        - $ref: '#/components/schemas/OrderSummary'
      properties:
        phone:
          type: string
        subtotal:
          type: number
          format: double
        discountAmount:
          type: number
          format: double
        shippingAmount:
          type: number
          format: double
        taxAmount:
          type: number
          format: double
        shippingAddress:
          $ref: './common.yaml#/components/schemas/Address'
        billingAddress:
          $ref: './common.yaml#/components/schemas/Address'
        paymentMethod:
          type: string
        paymentReference:
          type: string
        discountCode:
          type: string
        notes:
          type: string
        customerNotes:
          type: string
        lineItems:
          type: array
          items:
            $ref: '#/components/schemas/OrderLineItem'
        fulfillments:
          type: array
          items:
            type: object
            properties:
              id:
                type: string
                format: uuid
              status:
                type: string
              trackingNumber:
                type: string
              trackingCompany:
                type: string
              trackingUrl:
                type: string
              shippedAt:
                type: string
                format: date-time
        timeline:
          type: array
          items:
            $ref: '#/components/schemas/OrderTimelineEntry'
        cancelReason:
          type: string
        cancelledAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time

    OrderListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/OrderSummary'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'

    OrderDetailResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/OrderDetail'
```

---

## Step 13 — Create `openapi/components/schemas/customer.yaml`

```yaml
components:
  schemas:

    UpdateCustomerRequest:
      type: object
      properties:
        firstName:
          type: string
        lastName:
          type: string
        email:
          type: string
          format: email
        phone:
          type: string
        tags:
          type: array
          items:
            type: string
        notes:
          type: string
        acceptsMarketing:
          type: boolean

    CustomerSummary:
      type: object
      properties:
        id:
          type: string
          format: uuid
        email:
          type: string
        phone:
          type: string
        firstName:
          type: string
        lastName:
          type: string
        fullName:
          type: string
        acceptsMarketing:
          type: boolean
        tags:
          type: array
          items:
            type: string
        totalOrders:
          type: integer
        totalSpent:
          type: number
          format: double
        city:
          type: string
        country:
          type: string
        createdAt:
          type: string
          format: date-time

    CustomerDetail:
      allOf:
        - $ref: '#/components/schemas/CustomerSummary'
      properties:
        notes:
          type: string
        addresses:
          type: array
          items:
            $ref: './common.yaml#/components/schemas/Address'
        updatedAt:
          type: string
          format: date-time

    CustomerListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/CustomerSummary'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'

    CustomerDetailResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/CustomerDetail'
```

---

## Step 14 — Create `openapi/components/schemas/discount.yaml`

```yaml
components:
  schemas:

    DiscountType:
      type: string
      enum: [percentage, fixed_amount, free_shipping]

    CreateDiscountRequest:
      type: object
      required: [code, type, value]
      properties:
        code:
          type: string
          maxLength: 255
        type:
          $ref: '#/components/schemas/DiscountType'
        value:
          type: number
          format: double
          minimum: 0
        appliesTo:
          type: string
          enum: [all, products, collections]
          default: all
        targetIds:
          type: array
          items:
            type: string
            format: uuid
        minOrderAmount:
          type: number
          format: double
        minQuantity:
          type: integer
        usageLimit:
          type: integer
        oncePerCustomer:
          type: boolean
          default: false
        startsAt:
          type: string
          format: date-time
        endsAt:
          type: string
          format: date-time

    BulkGenerateDiscountsRequest:
      type: object
      required: [prefix, count, type, value]
      properties:
        prefix:
          type: string
          maxLength: 20
        count:
          type: integer
          minimum: 1
          maximum: 500
        type:
          $ref: '#/components/schemas/DiscountType'
        value:
          type: number
          format: double
        appliesTo:
          type: string
          enum: [all, products, collections]
          default: all
        minOrderAmount:
          type: number
          format: double
        usageLimit:
          type: integer
        startsAt:
          type: string
          format: date-time
        endsAt:
          type: string
          format: date-time

    Discount:
      type: object
      properties:
        id:
          type: string
          format: uuid
        code:
          type: string
        type:
          $ref: '#/components/schemas/DiscountType'
        value:
          type: number
          format: double
        appliesTo:
          type: string
        minOrderAmount:
          type: number
          format: double
        usageLimit:
          type: integer
        usedCount:
          type: integer
        oncePerCustomer:
          type: boolean
        isActive:
          type: boolean
        startsAt:
          type: string
          format: date-time
        endsAt:
          type: string
          format: date-time
        createdAt:
          type: string
          format: date-time

    DiscountListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/Discount'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'
```

---

## Step 15 — Create `openapi/components/schemas/media.yaml`

```yaml
components:
  schemas:

    UpdateMediaRequest:
      type: object
      properties:
        alt:
          type: string
          maxLength: 500
        folder:
          type: string
          maxLength: 255

    MediaAsset:
      type: object
      properties:
        id:
          type: string
          format: uuid
        filename:
          type: string
        originalUrl:
          type: string
        cdnUrl:
          type: string
        variants:
          type: object
          additionalProperties:
            type: string
          description: "Key-value map of variant name to URL e.g. {thumb: url, medium: url}"
        sizeBytes:
          type: integer
          format: int64
        mimeType:
          type: string
        alt:
          type: string
        folder:
          type: string
        createdAt:
          type: string
          format: date-time

    MediaListResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          type: object
          properties:
            items:
              type: array
              items:
                $ref: '#/components/schemas/MediaAsset'
            meta:
              $ref: './common.yaml#/components/schemas/PageMeta'

    MediaUploadResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/MediaAsset'
```

---

## Step 16 — Create `openapi/components/schemas/settings.yaml`

```yaml
components:
  schemas:

    UpdateGeneralSettingsRequest:
      type: object
      properties:
        name:
          type: string
          maxLength: 255
        tagline:
          type: string
          maxLength: 500
        contactEmail:
          type: string
          format: email
        contactPhone:
          type: string
        currency:
          type: string
          maxLength: 10
        language:
          type: string
          maxLength: 10
        timezone:
          type: string
          maxLength: 100

    ShippingZone:
      type: object
      required: [name, countries]
      properties:
        name:
          type: string
        countries:
          type: array
          items:
            type: string
        rates:
          type: array
          items:
            $ref: '#/components/schemas/ShippingRate'

    ShippingRate:
      type: object
      required: [name, type]
      properties:
        name:
          type: string
        type:
          type: string
          enum: [free, flat_rate, weight_based]
        price:
          type: number
          format: double
        minWeight:
          type: number
          format: double
        maxWeight:
          type: number
          format: double
        minOrderAmount:
          type: number
          format: double

    UpdateShippingRequest:
      type: object
      required: [zones]
      properties:
        zones:
          type: array
          items:
            $ref: '#/components/schemas/ShippingZone'

    UpdateTaxRequest:
      type: object
      properties:
        vatRate:
          type: number
          format: double
          minimum: 0
          maximum: 100
        isInclusive:
          type: boolean
          default: false
        exemptProductIds:
          type: array
          items:
            type: string
            format: uuid

    StoreSettings:
      type: object
      properties:
        id:
          type: string
          format: uuid
        name:
          type: string
        tagline:
          type: string
        contactEmail:
          type: string
        contactPhone:
          type: string
        logoUrl:
          type: string
        faviconUrl:
          type: string
        currency:
          type: string
        language:
          type: string
        timezone:
          type: string
        address:
          $ref: './common.yaml#/components/schemas/Address'
        shippingSettings:
          type: object
        taxSettings:
          type: object

    StoreSettingsResponse:
      type: object
      properties:
        success:
          type: boolean
        data:
          $ref: '#/components/schemas/StoreSettings'
```

---

## Step 17 — Create `openapi/components/schemas/builder.yaml`

```yaml
components:
  schemas:

    BuilderSection:
      type: object
      required: [id, type]
      properties:
        id:
          type: string
          description: Unique identifier for this section instance
        type:
          type: string
          enum:
            - hero_banner
            - image_text
            - text_block
            - product_grid
            - featured_product
            - product_carousel
            - image_gallery
            - video_embed
            - announcement_bar
            - testimonials
            - countdown_timer
            - newsletter_signup
            - contact_form
            - social_links
            - spacer
            - divider
        settings:
          type: object
          additionalProperties: true
          description: Section-specific settings — varies by type
        position:
          type: integer

    SaveBuilderPageRequest:
      type: object
      required: [title, sections]
      properties:
        title:
          type: string
          maxLength: 255
        sections:
          type: array
          items:
            $ref: '#/components/schemas/BuilderSection'
        isPublished:
          type: boolean
          default: false

    BuilderPage:
      type: object
      properties:
        id:
          type: string
          format: uuid
        slug:
          type: string
        title:
          type: string
        sections:
          type: array
          items:
            $ref: '#/components/schemas/BuilderSection'
        isPublished:
          type: boolean
        publishedAt:
          type: string
          format: date-time
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time

    ThemeSettings:
      type: object
      properties:
        templateId:
          type: string
        primaryColor:
          type: string
          pattern: '^#[0-9A-Fa-f]{6}$'
        secondaryColor:
          type: string
          pattern: '^#[0-9A-Fa-f]{6}$'
        backgroundColor:
          type: string
          pattern: '^#[0-9A-Fa-f]{6}$'
        textColor:
          type: string
          pattern: '^#[0-9A-Fa-f]{6}$'
        fontFamily:
          type: string
          enum: [inter, roboto, cairo, tajawal, poppins, playfair_display]
        borderRadiusStyle:
          type: string
          enum: [sharp, rounded, pill]

    UpdateThemeRequest:
      type: object
      properties:
        templateId:
          type: string
        settings:
          $ref: '#/components/schemas/ThemeSettings'

    StorePage:
      type: object
      properties:
        id:
          type: string
          format: uuid
        title:
          type: string
        slug:
          type: string
        bodyHtml:
          type: string
        seoTitle:
          type: string
        seoDescription:
          type: string
        isPublished:
          type: boolean
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time

    CreatePageRequest:
      type: object
      required: [title, slug]
      properties:
        title:
          type: string
          maxLength: 255
        slug:
          type: string
          maxLength: 255
        bodyHtml:
          type: string
        seoTitle:
          type: string
        seoDescription:
          type: string
        isPublished:
          type: boolean
          default: false

    NavigationMenuItem:
      type: object
      required: [label, url]
      properties:
        id:
          type: string
        label:
          type: string
        url:
          type: string
        target:
          type: string
          enum: [_self, _blank]
          default: _self
        children:
          type: array
          items:
            $ref: '#/components/schemas/NavigationMenuItem'

    UpdateNavigationRequest:
      type: object
      required: [items]
      properties:
        items:
          type: array
          items:
            $ref: '#/components/schemas/NavigationMenuItem'
```

---

## Step 18 — Create all path files

### `openapi/paths/auth.yaml`

```yaml
paths:
  /auth/admin/login:
    post:
      tags: [Auth]
      operationId: adminLogin
      summary: Admin login
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/AdminLoginRequest'
      responses:
        "200":
          description: Login successful
          content:
            application/json:
              schema:
                $ref: '../components/schemas/auth.yaml#/components/schemas/AdminLoginResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'

  /auth/merchant/login:
    post:
      tags: [Auth]
      operationId: merchantLogin
      summary: Merchant login
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/MerchantLoginRequest'
      responses:
        "200":
          description: Login successful
          content:
            application/json:
              schema:
                $ref: '../components/schemas/auth.yaml#/components/schemas/MerchantLoginResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'

  /auth/refresh:
    post:
      tags: [Auth]
      operationId: refreshToken
      summary: Refresh access token using refresh token
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/RefreshTokenRequest'
      responses:
        "200":
          description: Token refreshed
          content:
            application/json:
              schema:
                $ref: '../components/schemas/auth.yaml#/components/schemas/RefreshTokenResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'

  /auth/logout:
    post:
      tags: [Auth]
      operationId: logout
      summary: Logout and revoke refresh token
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/LogoutRequest'
      responses:
        "204":
          $ref: '../components/responses/common.yaml#/components/responses/NoContent'

  /auth/forgot-password:
    post:
      tags: [Auth]
      operationId: forgotPassword
      summary: Send password reset email
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/ForgotPasswordRequest'
      responses:
        "200":
          description: Reset email sent if account exists
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /auth/reset-password:
    post:
      tags: [Auth]
      operationId: resetPassword
      summary: Reset password using token from email
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/auth.yaml#/components/schemas/ResetPasswordRequest'
      responses:
        "200":
          description: Password reset successful
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
        "422":
          $ref: '../components/responses/common.yaml#/components/responses/UnprocessableEntity'

  /auth/me:
    get:
      tags: [Auth]
      operationId: getCurrentUser
      summary: Get current authenticated user profile
      responses:
        "200":
          description: Current user profile
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    oneOf:
                      - $ref: '../components/schemas/auth.yaml#/components/schemas/AdminProfile'
                      - $ref: '../components/schemas/auth.yaml#/components/schemas/MerchantProfile'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'
```

### `openapi/paths/admin-tenants.yaml`

```yaml
paths:
  /admin/tenants:
    get:
      tags: [Admin - Tenants]
      operationId: listTenants
      summary: List all tenants with pagination and filters
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortByParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortDirParam'
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantStatus'
        - name: planId
          in: query
          required: false
          schema:
            type: string
            format: uuid
        - name: expiringInDays
          in: query
          required: false
          schema:
            type: integer
          description: Filter tenants expiring within N days
      responses:
        "200":
          description: Tenant list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantListResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'
        "403":
          $ref: '../components/responses/common.yaml#/components/responses/Forbidden'

    post:
      tags: [Admin - Tenants]
      operationId: createTenant
      summary: Create new tenant — provisions schema and sends welcome email
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/tenant.yaml#/components/schemas/CreateTenantRequest'
      responses:
        "201":
          description: Tenant created and provisioned
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'
        "403":
          $ref: '../components/responses/common.yaml#/components/responses/Forbidden'
        "422":
          $ref: '../components/responses/common.yaml#/components/responses/UnprocessableEntity'

  /admin/tenants/{id}:
    get:
      tags: [Admin - Tenants]
      operationId: getTenantById
      summary: Get full tenant detail
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Tenant detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

    patch:
      tags: [Admin - Tenants]
      operationId: updateTenant
      summary: Update tenant information or plan
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/tenant.yaml#/components/schemas/UpdateTenantRequest'
      responses:
        "200":
          description: Tenant updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

  /admin/tenants/{id}/activate:
    post:
      tags: [Admin - Tenants]
      operationId: activateTenant
      summary: Set tenant status to active
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Tenant activated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

  /admin/tenants/{id}/suspend:
    post:
      tags: [Admin - Tenants]
      operationId: suspendTenant
      summary: Suspend tenant — storefront goes offline
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Tenant suspended
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'

  /admin/tenants/{id}/grace-period:
    post:
      tags: [Admin - Tenants]
      operationId: setGracePeriod
      summary: Set tenant to grace_period status
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Grace period set
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'

  /admin/tenants/{id}/cancel:
    post:
      tags: [Admin - Tenants]
      operationId: cancelTenant
      summary: Cancel tenant — schedules data archival in 90 days
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Tenant cancelled
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'

  /admin/tenants/{id}/impersonate:
    post:
      tags: [Admin - Tenants]
      operationId: impersonateTenant
      summary: Generate a short-lived merchant JWT for impersonation
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Impersonation token generated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/ImpersonateResponse'

  /admin/tenants/expiring:
    get:
      tags: [Admin - Tenants]
      operationId: getExpiringTenants
      summary: Get tenants expiring within N days
      parameters:
        - name: days
          in: query
          required: false
          schema:
            type: integer
            default: 30
      responses:
        "200":
          description: Expiring tenants list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantListResponse'
```

### `openapi/paths/admin-billing.yaml`

```yaml
paths:
  /admin/billing/payments:
    get:
      tags: [Admin - Billing]
      operationId: listPayments
      summary: List all logged payments
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - name: tenantId
          in: query
          required: false
          schema:
            type: string
            format: uuid
        - name: startDate
          in: query
          required: false
          schema:
            type: string
            format: date
        - name: endDate
          in: query
          required: false
          schema:
            type: string
            format: date
      responses:
        "200":
          description: Payment list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      items:
                        type: array
                        items:
                          $ref: '../components/schemas/billing.yaml#/components/schemas/PaymentRecord'
                      meta:
                        $ref: '../components/schemas/common.yaml#/components/schemas/PageMeta'

    post:
      tags: [Admin - Billing]
      operationId: logPayment
      summary: Log a manual payment received from merchant
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/billing.yaml#/components/schemas/LogPaymentRequest'
      responses:
        "201":
          description: Payment logged
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/PaymentRecord'

  /admin/billing/payments/{id}/confirm:
    post:
      tags: [Admin - Billing]
      operationId: confirmPayment
      summary: Confirm a payment and extend the tenant subscription
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Payment confirmed and subscription extended
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/PaymentRecord'

  /admin/billing/renewal-requests:
    get:
      tags: [Admin - Billing]
      operationId: listRenewalRequests
      summary: List renewal requests submitted by merchants
      parameters:
        - name: status
          in: query
          required: false
          schema:
            type: string
            enum: [pending, confirmed, rejected]
            default: pending
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
      responses:
        "200":
          description: Renewal requests list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      items:
                        type: array
                        items:
                          $ref: '../components/schemas/billing.yaml#/components/schemas/RenewalRequest'
                      meta:
                        $ref: '../components/schemas/common.yaml#/components/schemas/PageMeta'

  /admin/billing/renewal-requests/{id}/confirm:
    post:
      tags: [Admin - Billing]
      operationId: confirmRenewalRequest
      summary: Confirm a merchant renewal request — extends subscription and notifies merchant
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Renewal confirmed
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/RenewalRequest'

  /admin/billing/renewal-requests/{id}/reject:
    post:
      tags: [Admin - Billing]
      operationId: rejectRenewalRequest
      summary: Reject a renewal request and notify merchant
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/billing.yaml#/components/schemas/RejectRenewalRequest'
      responses:
        "200":
          description: Renewal rejected
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/RenewalRequest'

  /admin/billing/tenants/{id}/extend:
    post:
      tags: [Admin - Billing]
      operationId: extendSubscription
      summary: Manually extend a tenant subscription date
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/billing.yaml#/components/schemas/ExtendSubscriptionRequest'
      responses:
        "200":
          description: Subscription extended
          content:
            application/json:
              schema:
                $ref: '../components/schemas/tenant.yaml#/components/schemas/TenantDetailResponse'

  /admin/billing/revenue:
    get:
      tags: [Admin - Billing]
      operationId: getRevenueOverview
      summary: Get platform revenue overview and MRR
      parameters:
        - name: startDate
          in: query
          required: false
          schema:
            type: string
            format: date
        - name: endDate
          in: query
          required: false
          schema:
            type: string
            format: date
      responses:
        "200":
          description: Revenue overview
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/RevenueOverview'
```

### `openapi/paths/admin-plans.yaml`

```yaml
paths:
  /admin/plans:
    get:
      tags: [Admin - Plans]
      operationId: listPlans
      summary: List all plans including archived
      responses:
        "200":
          description: Plans list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanListResponse'

    post:
      tags: [Admin - Plans]
      operationId: createPlan
      summary: Create a new subscription plan
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/plan.yaml#/components/schemas/CreatePlanRequest'
      responses:
        "201":
          description: Plan created
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanDetailResponse'

  /admin/plans/{id}:
    get:
      tags: [Admin - Plans]
      operationId: getPlanById
      summary: Get plan with feature flag matrix
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Plan detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanDetailResponse'

    patch:
      tags: [Admin - Plans]
      operationId: updatePlan
      summary: Update plan details
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/plan.yaml#/components/schemas/UpdatePlanRequest'
      responses:
        "200":
          description: Plan updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanDetailResponse'

  /admin/plans/{id}/archive:
    post:
      tags: [Admin - Plans]
      operationId: archivePlan
      summary: Archive plan — existing merchants keep it but it is not offered to new merchants
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Plan archived
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanDetailResponse'

  /admin/plans/{id}/features:
    put:
      tags: [Admin - Plans]
      operationId: setPlanFeatures
      summary: Set feature flag values for a plan — replaces all existing
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/plan.yaml#/components/schemas/SetPlanFeaturesRequest'
      responses:
        "200":
          description: Features updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/PlanDetailResponse'

  /admin/feature-flags:
    get:
      tags: [Admin - Plans]
      operationId: listFeatureFlags
      summary: List all feature flag definitions
      responses:
        "200":
          description: Feature flags list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/plan.yaml#/components/schemas/FeatureFlagListResponse'

  /admin/tenants/{id}/feature-overrides:
    put:
      tags: [Admin - Plans]
      operationId: setTenantFeatureOverrides
      summary: Set per-merchant feature flag overrides
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/plan.yaml#/components/schemas/SetFeatureOverridesRequest'
      responses:
        "200":
          description: Overrides set
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
```

### `openapi/paths/admin-leads.yaml`

```yaml
paths:
  /admin/leads:
    get:
      tags: [Admin - Leads]
      operationId: listLeads
      summary: List all contact form leads
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/lead.yaml#/components/schemas/LeadStatus'
      responses:
        "200":
          description: Leads list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/lead.yaml#/components/schemas/LeadListResponse'

  /admin/leads/{id}:
    get:
      tags: [Admin - Leads]
      operationId: getLeadById
      summary: Get lead detail
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Lead detail
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/lead.yaml#/components/schemas/Lead'

    patch:
      tags: [Admin - Leads]
      operationId: updateLead
      summary: Update lead status and notes
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/lead.yaml#/components/schemas/UpdateLeadRequest'
      responses:
        "200":
          description: Lead updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/lead.yaml#/components/schemas/Lead'

  /admin/leads/{id}/convert:
    post:
      tags: [Admin - Leads]
      operationId: convertLead
      summary: Convert lead to tenant — returns pre-filled tenant creation data
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Lead conversion data
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/tenant.yaml#/components/schemas/CreateTenantRequest'
```

### `openapi/paths/admin-analytics.yaml`

```yaml
paths:
  /admin/analytics/overview:
    get:
      tags: [Admin - Analytics]
      operationId: getAdminAnalyticsOverview
      summary: Platform overview — total merchants, MRR, expiring, suspended
      responses:
        "200":
          description: Platform overview metrics
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      totalActiveMerchants:
                        type: integer
                      totalSuspendedMerchants:
                        type: integer
                      merchantsExpiringIn7Days:
                        type: integer
                      merchantsExpiringIn30Days:
                        type: integer
                      merchantsInGracePeriod:
                        type: integer
                      mrrEgp:
                        type: number
                        format: double
                      newLeadsThisWeek:
                        type: integer
                      pendingRenewalRequests:
                        type: integer

  /admin/audit-log:
    get:
      tags: [Admin - Analytics]
      operationId: getAuditLog
      summary: Get platform audit log
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - name: actorId
          in: query
          required: false
          schema:
            type: string
            format: uuid
        - name: entityType
          in: query
          required: false
          schema:
            type: string
        - name: startDate
          in: query
          required: false
          schema:
            type: string
            format: date-time
        - name: endDate
          in: query
          required: false
          schema:
            type: string
            format: date-time
      responses:
        "200":
          description: Audit log entries
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      items:
                        type: array
                        items:
                          type: object
                          properties:
                            id:
                              type: string
                              format: uuid
                            actorId:
                              type: string
                              format: uuid
                            actorType:
                              type: string
                            action:
                              type: string
                            entityType:
                              type: string
                            entityId:
                              type: string
                              format: uuid
                            beforeState:
                              type: object
                            afterState:
                              type: object
                            ipAddress:
                              type: string
                            createdAt:
                              type: string
                              format: date-time
                      meta:
                        $ref: '../components/schemas/common.yaml#/components/schemas/PageMeta'

  /admin/announcements:
    get:
      tags: [Admin - Analytics]
      operationId: listAnnouncements
      summary: List all platform announcements
      responses:
        "200":
          description: Announcements list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        id:
                          type: string
                          format: uuid
                        title:
                          type: string
                        body:
                          type: string
                        type:
                          type: string
                          enum: [info, warning, success]
                        startsAt:
                          type: string
                          format: date-time
                        endsAt:
                          type: string
                          format: date-time
                        createdAt:
                          type: string
                          format: date-time

    post:
      tags: [Admin - Analytics]
      operationId: createAnnouncement
      summary: Create a platform-wide announcement visible to all merchants
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              required: [title, body, type]
              properties:
                title:
                  type: string
                  maxLength: 255
                body:
                  type: string
                type:
                  type: string
                  enum: [info, warning, success]
                startsAt:
                  type: string
                  format: date-time
                endsAt:
                  type: string
                  format: date-time
      responses:
        "201":
          description: Announcement created
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /admin/announcements/{id}:
    delete:
      tags: [Admin - Analytics]
      operationId: deleteAnnouncement
      summary: Delete an announcement
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "204":
          $ref: '../components/responses/common.yaml#/components/responses/NoContent'
```

### `openapi/paths/merchant-analytics.yaml`

```yaml
paths:
  /merchant/analytics/overview:
    get:
      tags: [Merchant - Analytics]
      operationId: getMerchantAnalyticsOverview
      summary: Dashboard home — revenue, orders, customers, products counts
      parameters:
        - name: period
          in: query
          required: false
          schema:
            type: string
            enum: [today, 7d, 30d, 90d]
            default: 30d
      responses:
        "200":
          description: Dashboard overview metrics
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      revenueToday:
                        type: number
                        format: double
                      revenueThisWeek:
                        type: number
                        format: double
                      revenueThisMonth:
                        type: number
                        format: double
                      revenueChangePct:
                        type: number
                        format: double
                      ordersToday:
                        type: integer
                      ordersYesterday:
                        type: integer
                      ordersDelta:
                        type: integer
                      totalCustomers:
                        type: integer
                        format: int64
                      newCustomersThisWeek:
                        type: integer
                      activeProducts:
                        type: integer
                      outOfStockProducts:
                        type: integer

  /merchant/analytics/revenue:
    get:
      tags: [Merchant - Analytics]
      operationId: getMerchantRevenueChart
      summary: Revenue chart data for selected period
      parameters:
        - name: period
          in: query
          required: false
          schema:
            type: string
            enum: [7d, 30d, 90d, 12m]
            default: 30d
        - name: compareWithPrevious
          in: query
          required: false
          schema:
            type: boolean
            default: false
      responses:
        "200":
          description: Revenue chart data
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      totalRevenue:
                        type: number
                        format: double
                      changePct:
                        type: number
                        format: double
                      dataPoints:
                        type: array
                        items:
                          type: object
                          properties:
                            date:
                              type: string
                            revenue:
                              type: number
                              format: double
                      previousPeriodDataPoints:
                        type: array
                        items:
                          type: object
                          properties:
                            date:
                              type: string
                            revenue:
                              type: number
                              format: double

  /merchant/analytics/top-products:
    get:
      tags: [Merchant - Analytics]
      operationId: getTopProducts
      summary: Top 5 products by revenue and units
      parameters:
        - name: period
          in: query
          required: false
          schema:
            type: string
            enum: [7d, 30d, 90d]
            default: 30d
        - name: limit
          in: query
          required: false
          schema:
            type: integer
            default: 5
            maximum: 20
      responses:
        "200":
          description: Top products
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        productId:
                          type: string
                          format: uuid
                        title:
                          type: string
                        primaryImageUrl:
                          type: string
                        unitsSold:
                          type: integer
                        revenueEgp:
                          type: number
                          format: double
                        rank:
                          type: integer

  /merchant/analytics/recent-orders:
    get:
      tags: [Merchant - Analytics]
      operationId: getRecentOrders
      summary: Last 10 orders for dashboard home widget
      responses:
        "200":
          description: Recent orders
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      $ref: '../components/schemas/order.yaml#/components/schemas/OrderSummary'

  /merchant/announcements:
    get:
      tags: [Merchant - Analytics]
      operationId: getMerchantAnnouncements
      summary: Get active platform announcements visible to this merchant
      responses:
        "200":
          description: Active announcements
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        id:
                          type: string
                          format: uuid
                        title:
                          type: string
                        body:
                          type: string
                        type:
                          type: string
```

### `openapi/paths/merchant-products.yaml`

```yaml
paths:
  /merchant/products:
    get:
      tags: [Merchant - Products]
      operationId: listProducts
      summary: List all products with pagination and filters
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortByParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortDirParam'
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/product.yaml#/components/schemas/ProductStatus'
        - name: collectionId
          in: query
          required: false
          schema:
            type: string
            format: uuid
      responses:
        "200":
          description: Product list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/product.yaml#/components/schemas/ProductListResponse'
        "401":
          $ref: '../components/responses/common.yaml#/components/responses/Unauthorized'

    post:
      tags: [Merchant - Products]
      operationId: createProduct
      summary: Create a new product
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/CreateProductRequest'
      responses:
        "201":
          description: Product created
          content:
            application/json:
              schema:
                $ref: '../components/schemas/product.yaml#/components/schemas/ProductResponse'
        "422":
          $ref: '../components/responses/common.yaml#/components/responses/UnprocessableEntity'

  /merchant/products/{id}:
    get:
      tags: [Merchant - Products]
      operationId: getProductById
      summary: Get full product detail with variants, images, and options
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Product detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/product.yaml#/components/schemas/ProductDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

    patch:
      tags: [Merchant - Products]
      operationId: updateProduct
      summary: Partial update of product fields
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/UpdateProductRequest'
      responses:
        "200":
          description: Product updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/product.yaml#/components/schemas/ProductResponse'

    delete:
      tags: [Merchant - Products]
      operationId: deleteProduct
      summary: Archive product (soft delete)
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Product archived
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/products/bulk:
    post:
      tags: [Merchant - Products]
      operationId: bulkProductAction
      summary: Apply bulk action to multiple products
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/ProductBulkActionRequest'
      responses:
        "200":
          description: Bulk action completed
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/products/{id}/variants:
    post:
      tags: [Merchant - Products]
      operationId: addProductVariant
      summary: Add a new variant to a product
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/CreateVariantRequest'
      responses:
        "201":
          description: Variant added
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/product.yaml#/components/schemas/ProductVariant'

  /merchant/products/{id}/variants/{variantId}:
    patch:
      tags: [Merchant - Products]
      operationId: updateProductVariant
      summary: Update a product variant
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
        - name: variantId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/CreateVariantRequest'
      responses:
        "200":
          description: Variant updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/product.yaml#/components/schemas/ProductVariant'

    delete:
      tags: [Merchant - Products]
      operationId: deleteProductVariant
      summary: Delete a product variant
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
        - name: variantId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      responses:
        "200":
          description: Variant deleted
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/products/{id}/images:
    post:
      tags: [Merchant - Products]
      operationId: uploadProductImage
      summary: Upload a product image
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              required: [file]
              properties:
                file:
                  type: string
                  format: binary
                alt:
                  type: string
      responses:
        "201":
          description: Image uploaded
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/product.yaml#/components/schemas/ProductImage'

  /merchant/products/{id}/images/{imageId}:
    delete:
      tags: [Merchant - Products]
      operationId: deleteProductImage
      summary: Remove a product image
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
        - name: imageId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      responses:
        "200":
          description: Image removed
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/products/{id}/images/reorder:
    put:
      tags: [Merchant - Products]
      operationId: reorderProductImages
      summary: Reorder product images
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/ReorderImagesRequest'
      responses:
        "200":
          description: Images reordered
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/products/{id}/ai/description:
    post:
      tags: [Merchant - Products]
      operationId: generateProductDescription
      summary: AI-generate a product description based on title and category
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/product.yaml#/components/schemas/GenerateDescriptionRequest'
      responses:
        "200":
          description: Generated description
          content:
            application/json:
              schema:
                $ref: '../components/schemas/product.yaml#/components/schemas/GenerateDescriptionResponse'

  /merchant/products/import:
    post:
      tags: [Merchant - Products]
      operationId: importProducts
      summary: Import products via CSV file
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              required: [file]
              properties:
                file:
                  type: string
                  format: binary
      responses:
        "202":
          description: Import accepted — returns job ID for tracking
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      jobId:
                        type: string
                      message:
                        type: string

  /merchant/products/export:
    get:
      tags: [Merchant - Products]
      operationId: exportProducts
      summary: Export products to CSV
      parameters:
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/product.yaml#/components/schemas/ProductStatus'
      responses:
        "200":
          description: CSV file download
          content:
            text/csv:
              schema:
                type: string
                format: binary
```

### `openapi/paths/merchant-collections.yaml`

```yaml
paths:
  /merchant/collections:
    get:
      tags: [Merchant - Collections]
      operationId: listCollections
      summary: List all collections
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - name: type
          in: query
          required: false
          schema:
            type: string
            enum: [manual, automated]
      responses:
        "200":
          description: Collections list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      items:
                        type: array
                        items:
                          type: object
                          properties:
                            id:
                              type: string
                              format: uuid
                            title:
                              type: string
                            slug:
                              type: string
                            type:
                              type: string
                            productCount:
                              type: integer
                            imageUrl:
                              type: string
                            isPublished:
                              type: boolean
                      meta:
                        $ref: '../components/schemas/common.yaml#/components/schemas/PageMeta'

    post:
      tags: [Merchant - Collections]
      operationId: createCollection
      summary: Create a collection
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              required: [title, slug]
              properties:
                title:
                  type: string
                slug:
                  type: string
                description:
                  type: string
                type:
                  type: string
                  enum: [manual, automated]
                  default: manual
                imageUrl:
                  type: string
                rules:
                  type: object
                isPublished:
                  type: boolean
                  default: true
      responses:
        "201":
          description: Collection created
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/collections/{id}:
    get:
      tags: [Merchant - Collections]
      operationId: getCollectionById
      summary: Get collection with product list
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Collection detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

    patch:
      tags: [Merchant - Collections]
      operationId: updateCollection
      summary: Update collection
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              properties:
                title:
                  type: string
                description:
                  type: string
                isPublished:
                  type: boolean
      responses:
        "200":
          description: Collection updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

    delete:
      tags: [Merchant - Collections]
      operationId: deleteCollection
      summary: Delete collection — products are NOT deleted
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Collection deleted
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/collections/{id}/products:
    post:
      tags: [Merchant - Collections]
      operationId: addProductsToCollection
      summary: Add products to a manual collection
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              required: [productIds]
              properties:
                productIds:
                  type: array
                  items:
                    type: string
                    format: uuid
      responses:
        "200":
          description: Products added
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/collections/{id}/products/{productId}:
    delete:
      tags: [Merchant - Collections]
      operationId: removeProductFromCollection
      summary: Remove a product from a collection
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
        - name: productId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      responses:
        "200":
          description: Product removed
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/collections/{id}/products/reorder:
    put:
      tags: [Merchant - Collections]
      operationId: reorderCollectionProducts
      summary: Reorder products in a collection
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              type: object
              required: [productIds]
              properties:
                productIds:
                  type: array
                  items:
                    type: string
                    format: uuid
      responses:
        "200":
          description: Products reordered
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
```

### `openapi/paths/merchant-orders.yaml`

```yaml
paths:
  /merchant/orders:
    get:
      tags: [Merchant - Orders]
      operationId: listOrders
      summary: List all orders with filters
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/order.yaml#/components/schemas/OrderStatus'
        - name: financialStatus
          in: query
          required: false
          schema:
            $ref: '../components/schemas/order.yaml#/components/schemas/FinancialStatus'
        - name: fulfillmentStatus
          in: query
          required: false
          schema:
            $ref: '../components/schemas/order.yaml#/components/schemas/FulfillmentStatus'
        - name: startDate
          in: query
          required: false
          schema:
            type: string
            format: date
        - name: endDate
          in: query
          required: false
          schema:
            type: string
            format: date
      responses:
        "200":
          description: Orders list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderListResponse'

  /merchant/orders/{id}:
    get:
      tags: [Merchant - Orders]
      operationId: getOrderById
      summary: Full order detail with line items, timeline, fulfillments
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Order detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

  /merchant/orders/{id}/fulfill:
    post:
      tags: [Merchant - Orders]
      operationId: fulfillOrder
      summary: Mark order as fulfilled with optional tracking info
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/order.yaml#/components/schemas/FulfillOrderRequest'
      responses:
        "200":
          description: Order fulfilled
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderDetailResponse'

  /merchant/orders/{id}/refund:
    post:
      tags: [Merchant - Orders]
      operationId: refundOrder
      summary: Issue a full or partial refund
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/order.yaml#/components/schemas/RefundOrderRequest'
      responses:
        "200":
          description: Refund processed
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderDetailResponse'

  /merchant/orders/{id}/cancel:
    post:
      tags: [Merchant - Orders]
      operationId: cancelOrder
      summary: Cancel an order
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/order.yaml#/components/schemas/CancelOrderRequest'
      responses:
        "200":
          description: Order cancelled
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderDetailResponse'

  /merchant/orders/{id}/notes:
    post:
      tags: [Merchant - Orders]
      operationId: addOrderNote
      summary: Add an internal or customer-visible note to the order timeline
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/order.yaml#/components/schemas/AddOrderNoteRequest'
      responses:
        "200":
          description: Note added
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/orders/{id}/resend-confirmation:
    post:
      tags: [Merchant - Orders]
      operationId: resendOrderConfirmation
      summary: Resend order confirmation email to buyer
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Confirmation email sent
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/orders/export:
    get:
      tags: [Merchant - Orders]
      operationId: exportOrders
      summary: Export orders to CSV
      parameters:
        - name: status
          in: query
          required: false
          schema:
            $ref: '../components/schemas/order.yaml#/components/schemas/OrderStatus'
        - name: startDate
          in: query
          required: false
          schema:
            type: string
            format: date
        - name: endDate
          in: query
          required: false
          schema:
            type: string
            format: date
      responses:
        "200":
          description: CSV file download
          content:
            text/csv:
              schema:
                type: string
                format: binary
```

### `openapi/paths/merchant-customers.yaml`

```yaml
paths:
  /merchant/customers:
    get:
      tags: [Merchant - Customers]
      operationId: listCustomers
      summary: List all customers
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortByParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SortDirParam'
        - name: minSpent
          in: query
          required: false
          schema:
            type: number
            format: double
        - name: maxSpent
          in: query
          required: false
          schema:
            type: number
            format: double
      responses:
        "200":
          description: Customers list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/customer.yaml#/components/schemas/CustomerListResponse'

  /merchant/customers/{id}:
    get:
      tags: [Merchant - Customers]
      operationId: getCustomerById
      summary: Get customer profile with address book and order summary
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Customer detail
          content:
            application/json:
              schema:
                $ref: '../components/schemas/customer.yaml#/components/schemas/CustomerDetailResponse'
        "404":
          $ref: '../components/responses/common.yaml#/components/responses/NotFound'

    patch:
      tags: [Merchant - Customers]
      operationId: updateCustomer
      summary: Update customer information
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/customer.yaml#/components/schemas/UpdateCustomerRequest'
      responses:
        "200":
          description: Customer updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/customer.yaml#/components/schemas/CustomerDetailResponse'

  /merchant/customers/{id}/orders:
    get:
      tags: [Merchant - Customers]
      operationId: getCustomerOrders
      summary: Get customer order history
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
      responses:
        "200":
          description: Customer orders
          content:
            application/json:
              schema:
                $ref: '../components/schemas/order.yaml#/components/schemas/OrderListResponse'

  /merchant/customers/export:
    get:
      tags: [Merchant - Customers]
      operationId: exportCustomers
      summary: Export customers to CSV
      responses:
        "200":
          description: CSV file download
          content:
            text/csv:
              schema:
                type: string
                format: binary
```

### `openapi/paths/merchant-discounts.yaml`

```yaml
paths:
  /merchant/discounts:
    get:
      tags: [Merchant - Discounts]
      operationId: listDiscounts
      summary: List all discount codes
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - name: isActive
          in: query
          required: false
          schema:
            type: boolean
      responses:
        "200":
          description: Discounts list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/discount.yaml#/components/schemas/DiscountListResponse'

    post:
      tags: [Merchant - Discounts]
      operationId: createDiscount
      summary: Create a discount code
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/discount.yaml#/components/schemas/CreateDiscountRequest'
      responses:
        "201":
          description: Discount created
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/discount.yaml#/components/schemas/Discount'

  /merchant/discounts/{id}:
    get:
      tags: [Merchant - Discounts]
      operationId: getDiscountById
      summary: Get discount detail with usage stats
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Discount detail
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/discount.yaml#/components/schemas/Discount'

    patch:
      tags: [Merchant - Discounts]
      operationId: updateDiscount
      summary: Update a discount
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/discount.yaml#/components/schemas/CreateDiscountRequest'
      responses:
        "200":
          description: Discount updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/discount.yaml#/components/schemas/Discount'

  /merchant/discounts/{id}/deactivate:
    post:
      tags: [Merchant - Discounts]
      operationId: deactivateDiscount
      summary: Deactivate a discount immediately
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Discount deactivated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/discounts/generate:
    post:
      tags: [Merchant - Discounts]
      operationId: bulkGenerateDiscounts
      summary: Bulk generate unique discount codes with shared settings
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/discount.yaml#/components/schemas/BulkGenerateDiscountsRequest'
      responses:
        "201":
          description: Discount codes generated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      generatedCount:
                        type: integer
                      codes:
                        type: array
                        items:
                          type: string
```

### `openapi/paths/merchant-media.yaml`

```yaml
paths:
  /merchant/media/upload:
    post:
      tags: [Merchant - Media]
      operationId: uploadMedia
      summary: Upload a media file to the library
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              required: [file]
              properties:
                file:
                  type: string
                  format: binary
                folder:
                  type: string
                  default: general
                alt:
                  type: string
      responses:
        "201":
          description: File uploaded
          content:
            application/json:
              schema:
                $ref: '../components/schemas/media.yaml#/components/schemas/MediaUploadResponse'

  /merchant/media:
    get:
      tags: [Merchant - Media]
      operationId: listMedia
      summary: List media assets in the library
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SearchParam'
        - name: folder
          in: query
          required: false
          schema:
            type: string
        - name: mimeType
          in: query
          required: false
          schema:
            type: string
      responses:
        "200":
          description: Media list
          content:
            application/json:
              schema:
                $ref: '../components/schemas/media.yaml#/components/schemas/MediaListResponse'

  /merchant/media/{id}:
    patch:
      tags: [Merchant - Media]
      operationId: updateMedia
      summary: Update media asset alt text or folder
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/media.yaml#/components/schemas/UpdateMediaRequest'
      responses:
        "200":
          description: Asset updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/media.yaml#/components/schemas/MediaAsset'

    delete:
      tags: [Merchant - Media]
      operationId: deleteMedia
      summary: Delete media asset from storage and library
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Asset deleted
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
```

### `openapi/paths/merchant-settings.yaml`

```yaml
paths:
  /merchant/settings:
    get:
      tags: [Merchant - Settings]
      operationId: getStoreSettings
      summary: Get all store settings
      responses:
        "200":
          description: Store settings
          content:
            application/json:
              schema:
                $ref: '../components/schemas/settings.yaml#/components/schemas/StoreSettingsResponse'

  /merchant/settings/general:
    patch:
      tags: [Merchant - Settings]
      operationId: updateGeneralSettings
      summary: Update general store settings
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/settings.yaml#/components/schemas/UpdateGeneralSettingsRequest'
      responses:
        "200":
          description: Settings updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/settings.yaml#/components/schemas/StoreSettingsResponse'

  /merchant/settings/shipping:
    get:
      tags: [Merchant - Settings]
      operationId: getShippingSettings
      summary: Get shipping zones and rates
      responses:
        "200":
          description: Shipping settings
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

    put:
      tags: [Merchant - Settings]
      operationId: updateShippingSettings
      summary: Replace shipping configuration
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/settings.yaml#/components/schemas/UpdateShippingRequest'
      responses:
        "200":
          description: Shipping updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/settings/tax:
    get:
      tags: [Merchant - Settings]
      operationId: getTaxSettings
      summary: Get tax configuration
      responses:
        "200":
          description: Tax settings
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

    put:
      tags: [Merchant - Settings]
      operationId: updateTaxSettings
      summary: Update tax settings
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/settings.yaml#/components/schemas/UpdateTaxRequest'
      responses:
        "200":
          description: Tax updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/settings/logo:
    patch:
      tags: [Merchant - Settings]
      operationId: uploadStoreLogo
      summary: Upload and set the store logo
      requestBody:
        required: true
        content:
          multipart/form-data:
            schema:
              type: object
              required: [file]
              properties:
                file:
                  type: string
                  format: binary
      responses:
        "200":
          description: Logo updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/settings.yaml#/components/schemas/StoreSettingsResponse'
```

### `openapi/paths/merchant-builder.yaml`

```yaml
paths:
  /merchant/builder/pages:
    get:
      tags: [Merchant - Builder]
      operationId: listBuilderPages
      summary: List all builder pages
      responses:
        "200":
          description: Builder pages list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        id:
                          type: string
                          format: uuid
                        slug:
                          type: string
                        title:
                          type: string
                        isPublished:
                          type: boolean
                        updatedAt:
                          type: string
                          format: date-time

  /merchant/builder/pages/{slug}:
    get:
      tags: [Merchant - Builder]
      operationId: getBuilderPage
      summary: Get page builder configuration by slug
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/SlugPathParam'
      responses:
        "200":
          description: Builder page config
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/BuilderPage'

    put:
      tags: [Merchant - Builder]
      operationId: saveBuilderPage
      summary: Save page builder configuration
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/SlugPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/builder.yaml#/components/schemas/SaveBuilderPageRequest'
      responses:
        "200":
          description: Page saved
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/BuilderPage'

  /merchant/theme:
    get:
      tags: [Merchant - Builder]
      operationId: getThemeSettings
      summary: Get current theme settings
      responses:
        "200":
          description: Theme settings
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/ThemeSettings'

    put:
      tags: [Merchant - Builder]
      operationId: updateThemeSettings
      summary: Update theme settings
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/builder.yaml#/components/schemas/UpdateThemeRequest'
      responses:
        "200":
          description: Theme updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/ThemeSettings'

  /merchant/pages:
    get:
      tags: [Merchant - Builder]
      operationId: listStorePages
      summary: List all custom store pages
      responses:
        "200":
          description: Pages list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      $ref: '../components/schemas/builder.yaml#/components/schemas/StorePage'

    post:
      tags: [Merchant - Builder]
      operationId: createStorePage
      summary: Create a custom store page
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/builder.yaml#/components/schemas/CreatePageRequest'
      responses:
        "201":
          description: Page created
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/StorePage'

  /merchant/pages/{id}:
    get:
      tags: [Merchant - Builder]
      operationId: getStorePageById
      summary: Get a store page
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Page detail
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/StorePage'

    patch:
      tags: [Merchant - Builder]
      operationId: updateStorePage
      summary: Update a store page
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/builder.yaml#/components/schemas/CreatePageRequest'
      responses:
        "200":
          description: Page updated
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/builder.yaml#/components/schemas/StorePage'

    delete:
      tags: [Merchant - Builder]
      operationId: deleteStorePage
      summary: Delete a store page
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/IdPathParam'
      responses:
        "200":
          description: Page deleted
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'

  /merchant/navigation:
    get:
      tags: [Merchant - Builder]
      operationId: getNavigationMenus
      summary: Get all navigation menus
      responses:
        "200":
          description: Navigation menus
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        id:
                          type: string
                          format: uuid
                        title:
                          type: string
                        handle:
                          type: string
                        items:
                          type: array
                          items:
                            $ref: '../components/schemas/builder.yaml#/components/schemas/NavigationMenuItem'

  /merchant/navigation/{handle}:
    put:
      tags: [Merchant - Builder]
      operationId: updateNavigationMenu
      summary: Update a navigation menu by handle
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/HandlePathParam'
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/builder.yaml#/components/schemas/UpdateNavigationRequest'
      responses:
        "200":
          description: Navigation updated
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
```

### `openapi/paths/merchant-subscription.yaml`

```yaml
paths:
  /merchant/subscription:
    get:
      tags: [Merchant - Subscription]
      operationId: getSubscriptionInfo
      summary: Get current subscription plan, renewal date, and status
      responses:
        "200":
          description: Subscription info
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/SubscriptionInfo'

  /merchant/subscription/history:
    get:
      tags: [Merchant - Subscription]
      operationId: getPaymentHistory
      summary: Get payment history for this merchant
      parameters:
        - $ref: '../components/parameters/common.yaml#/components/parameters/PageParam'
        - $ref: '../components/parameters/common.yaml#/components/parameters/SizeParam'
      responses:
        "200":
          description: Payment history
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: object
                    properties:
                      items:
                        type: array
                        items:
                          $ref: '../components/schemas/billing.yaml#/components/schemas/PaymentRecord'
                      meta:
                        $ref: '../components/schemas/common.yaml#/components/schemas/PageMeta'

  /merchant/subscription/renewal-request:
    post:
      tags: [Merchant - Subscription]
      operationId: submitRenewalRequest
      summary: Submit a renewal request with payment reference
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/billing.yaml#/components/schemas/SubmitRenewalRequest'
      responses:
        "201":
          description: Renewal request submitted
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    $ref: '../components/schemas/billing.yaml#/components/schemas/RenewalRequest'

  /merchant/subscription/features:
    get:
      tags: [Merchant - Subscription]
      operationId: getSubscriptionFeatures
      summary: Get all feature flags and current values for this tenant
      responses:
        "200":
          description: Feature flag values
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        key:
                          type: string
                        name:
                          type: string
                        value:
                          type: string
                        source:
                          type: string
                          enum: [plan, override, default]
```

### `openapi/paths/public.yaml`

```yaml
paths:
  /public/leads:
    post:
      tags: [Public]
      operationId: submitLead
      summary: Submit a contact form lead — no authentication required
      security: []
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '../components/schemas/lead.yaml#/components/schemas/CreateLeadRequest'
      responses:
        "201":
          description: Lead submitted successfully
          content:
            application/json:
              schema:
                $ref: '../components/schemas/common.yaml#/components/schemas/ApiResponse'
        "422":
          $ref: '../components/responses/common.yaml#/components/responses/UnprocessableEntity'

  /public/plans:
    get:
      tags: [Public]
      operationId: getPublicPlans
      summary: Get all public plans for pricing page — no authentication required
      security: []
      responses:
        "200":
          description: Public plans list
          content:
            application/json:
              schema:
                type: object
                properties:
                  success:
                    type: boolean
                  data:
                    type: array
                    items:
                      type: object
                      properties:
                        name:
                          type: string
                        slug:
                          type: string
                        priceMonthlyEgp:
                          type: number
                          format: double
                        priceAnnualEgp:
                          type: number
                          format: double
                        description:
                          type: string
                        sortOrder:
                          type: integer
                        features:
                          type: array
                          items:
                            type: object
                            properties:
                              key:
                                type: string
                              name:
                                type: string
                              value:
                                type: string
```

---

## Step 19 — Validate the spec

Run the following to validate all YAML files are correct before proceeding:

```bash
# Install the CLI if not already installed
npm install -g @openapitools/openapi-generator-cli

# Validate the root spec
openapi-generator-cli validate -i openapi/specs/platform-api.yaml

# Expected output:
# Validating spec (openapi/specs/platform-api.yaml)
# No validation issues detected.
```

Fix any validation errors before moving to the next plan.

---

## Completion Checklist

Before marking this plan complete, verify:

- [ ] `openapi/` folder exists at repo root
- [ ] `openapi/specs/platform-api.yaml` exists and is valid
- [ ] All 17 path files exist in `openapi/paths/`
- [ ] All 14 schema files exist in `openapi/components/schemas/`
- [ ] `openapi/components/parameters/common.yaml` exists
- [ ] `openapi/components/responses/common.yaml` exists
- [ ] `openapi-generator-cli validate` passes with no errors
- [ ] Every operationId across all path files is unique
- [ ] All `$ref` paths resolve correctly

---

## What comes next

Once this plan is complete, proceed to `PLAN-02-spring-boot-init.md` which sets up the Spring Boot project and configures the Maven plugin to generate Java code from this spec.