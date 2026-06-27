package com.merchie.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

/**
 * Renders security failures using the API's error envelope so an unauthenticated
 * (401) or forbidden (403) request matches the OpenAPI {@code ErrorResponse} shape,
 * exactly like {@link com.merchie.common.error.GlobalExceptionHandler} does for
 * business errors thrown inside controllers.
 *
 * <p>This runs in the servlet filter chain, outside Spring MVC, so the envelope is
 * written directly rather than through an HTTP message converter. The {@code code}
 * and {@code message} values are fixed server constants; they are escaped anyway to
 * keep the output valid JSON.
 */
@Component
public class JwtAuthErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        write(response, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED",
                "Authentication is required to access this resource");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        write(response, HttpStatus.FORBIDDEN, "FORBIDDEN",
                "You do not have permission to access this resource");
    }

    private void write(HttpServletResponse response, HttpStatus status, String code, String message)
            throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = "{\"success\":false,\"error\":{\"code\":\"" + escape(code)
                + "\",\"message\":\"" + escape(message)
                + "\"},\"timestamp\":\"" + OffsetDateTime.now() + "\"}";
        response.getWriter().write(json);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
