package com.merchie.security;

import com.merchie.common.error.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Helpers for reading the {@link AuthenticatedMerchant} principal bound to the
 * current request by {@link JwtAuthenticationFilter}. Feature delegates use
 * {@link #require()} to obtain the caller without re-parsing the token.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * @return the authenticated merchant for the current request.
     * @throws BusinessException 401 when no merchant is authenticated.
     */
    public static AuthenticatedMerchant require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedMerchant merchant) {
            return merchant;
        }
        throw BusinessException.unauthorized("Authentication required");
    }
}
