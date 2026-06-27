package com.merchie.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

/**
 * Mints and validates stateless HS256 access tokens carrying the tenant identity,
 * and generates opaque refresh tokens (persisted/revoked in the control DB).
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final String issuer;
    private final Duration accessTtl;
    private final Duration refreshTtl;
    private final SecureRandom random = new SecureRandom();

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.issuer}") String issuer,
            @Value("${app.jwt.access-ttl-seconds}") long accessTtlSeconds,
            @Value("${app.jwt.refresh-ttl-seconds}") long refreshTtlSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.issuer = issuer;
        this.accessTtl = Duration.ofSeconds(accessTtlSeconds);
        this.refreshTtl = Duration.ofSeconds(refreshTtlSeconds);
    }

    public String createAccessToken(AuthenticatedMerchant m) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(m.accountId().toString())
                .issuer(issuer)
                .claim("tenantId", m.tenantId())
                .claim("storeSlug", m.storeSlug())
                .claim("role", m.role())
                .claim("email", m.email())
                .claim("fullName", m.fullName())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtl)))
                .signWith(key)
                .compact();
    }

    /** Validates the token and rebuilds the principal. Throws on any invalidity. */
    public AuthenticatedMerchant parseAccessToken(String token) {
        Claims c = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new AuthenticatedMerchant(
                UUID.fromString(c.getSubject()),
                c.get("tenantId", String.class),
                c.get("storeSlug", String.class),
                c.get("role", String.class),
                c.get("email", String.class),
                c.get("fullName", String.class));
    }

    /** A random, opaque refresh token (stored and revocable in the control DB). */
    public String newOpaqueToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public Duration refreshTtl() {
        return refreshTtl;
    }
}
