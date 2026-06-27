package com.merchie.modules.auth.service;

import com.merchie.common.error.BusinessException;
import com.merchie.control.MerchantAccount;
import com.merchie.control.RefreshToken;
import com.merchie.control.TenantDescriptor;
import com.merchie.control.TenantRegistryService;
import com.merchie.control.repository.MerchantAccountRepository;
import com.merchie.control.repository.PasswordResetTokenRepository;
import com.merchie.control.repository.PasswordResetTokenRepository.ResetToken;
import com.merchie.control.repository.RefreshTokenRepository;
import com.merchie.email.EmailService;
import com.merchie.security.AuthenticatedMerchant;
import com.merchie.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Merchant authentication against the control plane: it verifies credentials and
 * mints tokens, resolves the caller's tenant so the access token carries it, and
 * manages refresh / password-reset tokens.
 *
 * <p>All persistence here targets the <b>control database</b> via JdbcTemplate
 * repositories (each call is a single autocommit statement); it deliberately
 * carries no {@code @Transactional}, since the only transaction manager in the
 * context drives the per-tenant JPA unit, which is a different database.
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final Duration RESET_TOKEN_TTL = Duration.ofHours(1);

    private final MerchantAccountRepository accounts;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final TenantRegistryService tenantRegistry;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthService(MerchantAccountRepository accounts,
                       RefreshTokenRepository refreshTokens,
                       PasswordResetTokenRepository resetTokens,
                       TenantRegistryService tenantRegistry,
                       JwtService jwtService,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.accounts = accounts;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.tenantRegistry = tenantRegistry;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /** Result of a successful login: the issued tokens plus the data needed to describe the caller and store. */
    public record LoginResult(String accessToken, String refreshToken, MerchantAccount account, TenantDescriptor store) {
    }

    public LoginResult login(String email, String rawPassword, String storeSlug) {
        MerchantAccount account = accounts.findByEmailAndStoreSlug(email, storeSlug)
                .orElseThrow(() -> BusinessException.unauthorized("Invalid email or password"));
        if (!passwordEncoder.matches(rawPassword, account.passwordHash())) {
            throw BusinessException.unauthorized("Invalid email or password");
        }
        requireActiveAccount(account);

        // Validates the store exists and is active, and supplies its display info.
        TenantDescriptor store = tenantRegistry.resolveByStoreSlug(storeSlug);

        String accessToken = jwtService.createAccessToken(toPrincipal(account));
        String refreshToken = jwtService.newOpaqueToken();
        refreshTokens.save(refreshToken, account.id(), account.tenantId(), account.storeSlug(),
                Instant.now().plus(jwtService.refreshTtl()));
        return new LoginResult(accessToken, refreshToken, account, store);
    }

    /** Issues a fresh access token from a valid, unrevoked refresh token. */
    public String refresh(String refreshToken) {
        RefreshToken stored = refreshTokens.find(refreshToken)
                .orElseThrow(() -> BusinessException.unauthorized("Invalid refresh token"));
        if (!stored.isUsable()) {
            throw BusinessException.unauthorized("Refresh token is expired or revoked");
        }
        MerchantAccount account = accounts.findById(stored.accountId())
                .orElseThrow(() -> BusinessException.unauthorized("Account no longer exists"));
        requireActiveAccount(account);
        // Reject refresh if the store has since been suspended.
        tenantRegistry.resolveByTenantId(account.tenantId());
        return jwtService.createAccessToken(toPrincipal(account));
    }

    /** Revokes a refresh token. Idempotent: revoking an unknown/already-revoked token is a no-op. */
    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    /**
     * Starts a password reset if the account exists. Always succeeds silently from
     * the caller's perspective so the endpoint cannot be used to enumerate accounts.
     */
    public void forgotPassword(String email, String storeSlug) {
        accounts.findByEmailAndStoreSlug(email, storeSlug).ifPresent(account -> {
            String token = jwtService.newOpaqueToken();
            resetTokens.save(token, account.id(), Instant.now().plus(RESET_TOKEN_TTL));
            emailService.send(account.email(), "Reset your password",
                    "We received a request to reset your password. Use this token within one hour to set a "
                            + "new password:\n\n" + token + "\n\nIf you didn't request this, you can ignore this email.");
            log.debug("Password reset email dispatched for account {} (store {})", account.id(), storeSlug);
        });
    }

    /** Completes a password reset using a single-use token. */
    public void resetPassword(String token, String newPassword) {
        ResetToken reset = resetTokens.find(token)
                .orElseThrow(() -> BusinessException.unprocessable("INVALID_RESET_TOKEN",
                        "Invalid or expired reset token"));
        if (!reset.isUsable()) {
            throw BusinessException.unprocessable("INVALID_RESET_TOKEN",
                    "Invalid or expired reset token");
        }
        accounts.updatePasswordHash(reset.accountId(), passwordEncoder.encode(newPassword));
        resetTokens.markUsed(token);
    }

    private void requireActiveAccount(MerchantAccount account) {
        if (!"active".equalsIgnoreCase(account.status())) {
            throw BusinessException.forbidden("ACCOUNT_INACTIVE",
                    "Account is not active (status: " + account.status() + ")");
        }
    }

    private AuthenticatedMerchant toPrincipal(MerchantAccount account) {
        return new AuthenticatedMerchant(account.id(), account.tenantId(), account.storeSlug(),
                account.role(), account.email(), account.fullName());
    }
}
