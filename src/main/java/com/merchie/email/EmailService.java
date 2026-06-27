package com.merchie.email;

/**
 * Outbound transactional email (password resets, order notifications). The dev
 * implementation logs messages; a production implementation would send via SMTP or
 * an email provider. Callers compose the subject/body — keeping this interface a
 * thin transport so templates live with the feature that owns them.
 */
public interface EmailService {

    void send(String to, String subject, String body);
}
