package com.merchie.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Development {@link EmailService} that logs messages instead of sending them, so
 * flows (password reset, order notifications) are testable without an email
 * provider. Replace with an SMTP/provider-backed bean in production.
 */
@Service
public class LoggingEmailService implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailService.class);

    @Override
    public void send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            log.warn("[EMAIL] skipped — no recipient (subject: {})", subject);
            return;
        }
        log.info("[EMAIL] to={} | subject=\"{}\"\n{}", to, subject, body);
    }
}
