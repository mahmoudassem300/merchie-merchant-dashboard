package com.merchie.control.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Single-use password reset tokens stored in the control database. */
@Repository
public class PasswordResetTokenRepository {

    /** Minimal projection: the account to reset, plus validity. */
    public record ResetToken(UUID accountId, Instant expiresAt, boolean used) {
        public boolean isUsable() {
            return !used && Instant.now().isBefore(expiresAt);
        }
    }

    private static final RowMapper<ResetToken> MAPPER = (rs, n) -> new ResetToken(
            rs.getObject("account_id", UUID.class),
            rs.getTimestamp("expires_at").toInstant(),
            rs.getBoolean("used"));

    private final JdbcTemplate jdbc;

    public PasswordResetTokenRepository(JdbcTemplate controlJdbcTemplate) {
        this.jdbc = controlJdbcTemplate;
    }

    public void save(String token, UUID accountId, Instant expiresAt) {
        jdbc.update("""
                INSERT INTO password_reset_tokens (token, account_id, expires_at, used)
                VALUES (?, ?, ?, FALSE)
                """, token, accountId, Timestamp.from(expiresAt));
    }

    public Optional<ResetToken> find(String token) {
        return jdbc.query("""
                SELECT account_id, expires_at, used
                FROM password_reset_tokens WHERE token = ?
                """, MAPPER, token).stream().findFirst();
    }

    public void markUsed(String token) {
        jdbc.update("UPDATE password_reset_tokens SET used = TRUE WHERE token = ?", token);
    }
}
