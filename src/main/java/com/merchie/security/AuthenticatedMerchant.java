package com.merchie.security;

import java.util.UUID;

/**
 * The authenticated principal placed in the Spring SecurityContext for the
 * duration of a request, derived from the validated access token.
 */
public record AuthenticatedMerchant(
        UUID accountId,
        String tenantId,
        String storeSlug,
        String role,
        String email,
        String fullName) {
}
