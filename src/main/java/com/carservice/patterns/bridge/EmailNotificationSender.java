package com.carservice.patterns.bridge;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Bridge Pattern - Concrete Implementor B.
 *
 * Simulates email delivery by logging the message at INFO level.
 * In a production system this would integrate with an SMTP/SES client,
 * but the abstraction layer above it would remain unchanged.
 */
@Slf4j
@Component
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(Long customerId, String message) {
        // Simulated email — replace with real SMTP/SES integration if needed
        log.info("[EMAIL] To customer #{}: {}", customerId, message);
    }
}
