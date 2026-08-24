package com.carservice.patterns.bridge;

/**
 * Bridge Pattern - Refined Abstraction B.
 *
 * Handles payment-due notifications. Formats a message prompting the customer
 * to complete payment, then delegates delivery to the injected sender.
 *
 * Example context: "₹4500.00" → "Your service is complete. Payment due: ₹4500.00"
 */
public class PaymentNotification extends AbstractNotification {

    public PaymentNotification(NotificationSender sender) {
        super(sender);
    }

    @Override
    public void notify(Long customerId, String context) {
        String message = "Your service is complete. Please proceed with payment of: " + context;
        sender.send(customerId, message);
    }
}
