package com.merchie.multitenancy;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

/**
 * Tells Hibernate which tenant the current operation belongs to, read from
 * {@link TenantContext}. When nothing is bound it returns a sentinel that the
 * connection provider refuses to open — so a stray query outside a request
 * (i.e. outside any tenant) fails loudly instead of touching a random database.
 */
@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    /** Sentinel returned when no tenant is bound; never maps to a real database. */
    public static final String UNRESOLVED = "__unresolved__";

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenant = TenantContext.getTenant();
        return tenant != null ? tenant : UNRESOLVED;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
