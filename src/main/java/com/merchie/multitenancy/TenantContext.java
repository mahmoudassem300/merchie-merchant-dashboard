package com.merchie.multitenancy;

/**
 * Holds the current request's tenant id (a control-DB tenant identifier) on a
 * thread-local. The JWT authentication filter sets it from the access token and
 * clears it after the request; Hibernate's {@link TenantIdentifierResolver} reads
 * it to pick the merchant's database for every query.
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenant(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    /** @return the current tenant id, or {@code null} when none is bound. */
    public static String getTenant() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
