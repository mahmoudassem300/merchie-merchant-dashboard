package com.merchie.security;

import com.merchie.multitenancy.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authenticates each request from a {@code Bearer} access token: it rebuilds the
 * {@link AuthenticatedMerchant} principal, binds the tenant to {@link TenantContext}
 * (so Hibernate routes queries to the merchant's database), and stores the
 * principal in the Spring SecurityContext.
 *
 * <p>Requests without a token (or with an invalid one) are left unauthenticated;
 * the security chain then rejects protected endpoints via the configured entry
 * point. {@link TenantContext} is always cleared after the request so a pooled
 * thread never leaks one tenant's binding into the next request.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            authenticate(header.substring(BEARER_PREFIX.length()));
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private void authenticate(String token) {
        try {
            AuthenticatedMerchant merchant = jwtService.parseAccessToken(token);
            TenantContext.setTenant(merchant.tenantId());
            var authentication = new UsernamePasswordAuthenticationToken(
                    merchant, null, List.of(new SimpleGrantedAuthority("ROLE_" + merchant.role())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (RuntimeException invalidToken) {
            // Malformed/expired/forged token: stay unauthenticated; protected
            // endpoints are then rejected by the authentication entry point.
            SecurityContextHolder.clearContext();
            TenantContext.clear();
        }
    }
}
