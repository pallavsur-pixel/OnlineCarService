package com.carservice.patterns.bridge;

/**
 * Bridge Pattern - Refined Abstraction A.
 *
 * Handles status-change notifications. Formats a human-readable message
 * from the new status string, then delegates delivery to the injected sender.
 *
 * Example context: "APPROVED" → "Your service request has been APPROVED."
 */
public class ServiceStatusNotification extends AbstractNotification {

    public ServiceStatusNotification(NotificationSender sender) {
        super(sender);
    }

    @Override
    public void notify(Long customerId, String context) {
        String message = "Your service request status has been updated to: " + context;
        sender.send(customerId, message);
    }
}
