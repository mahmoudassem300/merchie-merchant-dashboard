package com.merchie.control;

import java.util.UUID;

/**
 * A merchant login account, stored in the admin-owned control database.
 * Read for authentication; {@code passwordHash} is updated on self-service reset.
 */
public record MerchantAccount(
        UUID id,
        String email,
        String passwordHash,
        String fullName,
        String role,
        String storeSlug,
        String tenantId,
        String status) {
}
