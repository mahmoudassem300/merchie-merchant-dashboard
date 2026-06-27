package com.merchie.control.repository;

import com.merchie.control.RefreshToken;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Opaque, revocable refresh tokens stored in the control database. */
@Repository
public class RefreshTokenRepository {

    private static final RowMapper<RefreshToken> MAPPER = (rs, n) -> new RefreshToken(
            rs.getString("token"),
            rs.getObject("account_id", UUID.class),
            rs.getString("tenant_id"),
            rs.getString("store_slug"),
            rs.getTimestamp("expires_at").toInstant(),
            rs.getBoolean("revoked"));

    private final JdbcTemplate jdbc;

    public RefreshTokenRepository(JdbcTemplate controlJdbcTemplate) {
        this.jdbc = controlJdbcTemplate;
    }

    public void save(String token, UUID accountId, String tenantId, String storeSlug, Instant expiresAt) {
        jdbc.update("""
                INSERT INTO refresh_tokens (token, account_id, tenant_id, store_slug, expires_at, revoked)
                VALUES (?, ?, ?::uuid, ?, ?, FALSE)
                """, token, accountId, tenantId, storeSlug, Timestamp.from(expiresAt));
    }

    public Optional<RefreshToken> find(String token) {
        return jdbc.query("""
                SELECT token, account_id, tenant_id, store_slug, expires_at, revoked
                FROM refresh_tokens WHERE token = ?
                """, MAPPER, token).stream().findFirst();
    }

    public void revoke(String token) {
        jdbc.update("UPDATE refresh_tokens SET revoked = TRUE WHERE token = ?", token);
    }
}
