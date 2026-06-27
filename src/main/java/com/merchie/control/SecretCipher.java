package com.merchie.control;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Decrypts the per-tenant database password stored in
 * {@code tenant_datasources.db_password_enc}. The admin app encrypts with the
 * same shared key + salt (AES-256-GCM via Spring Security {@link Encryptors#delux}).
 *
 * <p>When {@code app.tenant.secret} is blank (local dev), the stored value is
 * treated as plaintext so developers can seed the control DB without encrypting.
 * The secret MUST be set in production.
 */
@Component
public class SecretCipher {

    /** Fixed hex salt; the admin app must use the same value. */
    private static final String SALT = "5c0744940b5c369b";

    private final TextEncryptor encryptor; // null in dev (no secret)

    public SecretCipher(@Value("${app.tenant.secret:}") String secret) {
        this.encryptor = StringUtils.hasText(secret)
                ? Encryptors.delux(secret, SALT)
                : null;
    }

    /** @return the decrypted password, or the input unchanged when no secret is configured. */
    public String decrypt(String stored) {
        if (stored == null) {
            return null;
        }
        return encryptor != null ? encryptor.decrypt(stored) : stored;
    }
}
