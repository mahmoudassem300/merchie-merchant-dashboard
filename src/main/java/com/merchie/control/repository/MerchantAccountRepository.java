package com.merchie.control.repository;

import com.merchie.control.MerchantAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Reads/updates merchant login accounts in the control database (JdbcTemplate;
 * intentionally not JPA — the control DB is outside the tenant persistence unit).
 */
@Repository
public class MerchantAccountRepository {

    private static final RowMapper<MerchantAccount> MAPPER = (rs, n) -> new MerchantAccount(
            rs.getObject("id", UUID.class),
            rs.getString("email"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            rs.getString("role"),
            rs.getString("store_slug"),
            rs.getString("tenant_id"),
            rs.getString("status"));

    private final JdbcTemplate jdbc;

    public MerchantAccountRepository(JdbcTemplate controlJdbcTemplate) {
        this.jdbc = controlJdbcTemplate;
    }

    public Optional<MerchantAccount> findByEmailAndStoreSlug(String email, String storeSlug) {
        return jdbc.query("""
                SELECT id, email, password_hash, full_name, role, store_slug, tenant_id, status
                FROM merchant_accounts
                WHERE lower(email) = lower(?) AND store_slug = ?
                """, MAPPER, email, storeSlug).stream().findFirst();
    }

    public Optional<MerchantAccount> findById(UUID id) {
        return jdbc.query("""
                SELECT id, email, password_hash, full_name, role, store_slug, tenant_id, status
                FROM merchant_accounts WHERE id = ?
                """, MAPPER, id).stream().findFirst();
    }

    public void updatePasswordHash(UUID accountId, String passwordHash) {
        jdbc.update("UPDATE merchant_accounts SET password_hash = ? WHERE id = ?",
                passwordHash, accountId);
    }
}
