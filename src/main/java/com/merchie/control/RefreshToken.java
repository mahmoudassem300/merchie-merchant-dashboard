package com.merchie.control;

import java.time.Instant;
import java.util.UUID;

/** A persisted (revocable) refresh token row in the control database. */
public record RefreshToken(
        String token,
        UUID accountId,
        String tenantId,
        String storeSlug,
        Instant expiresAt,
        boolean revoked) {

    public boolean isUsable() {
        return !revoked && Instant.now().isBefore(expiresAt);
    }
}
