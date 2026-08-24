package com.carservice.patterns.bridge;

/**
 * Bridge Pattern - Abstraction.
 *
 * Holds a reference to a {@link NotificationSender} (the implementor) and
 * delegates the actual delivery to it. Subclasses define WHAT to send;
 * the injected sender decides HOW to deliver it.
 *
 * This separation means new notification types and new delivery channels
 * can be added independently — the "bridge" between the two hierarchies.
 */
public abstract class AbstractNotification {

    /** The delivery mechanism — injected at construction time. */
    protected final NotificationSender sender;

    protected AbstractNotification(NotificationSender sender) {
        this.sender = sender;
    }

    /**
     * Sends a notification to the customer using the provided context.
     *
     * @param customerId the ID of the recipient customer
     * @param context    domain-specific data used to format the message
     *                   (e.g. status string, amount string)
     */
    public abstract void notify(Long customerId, String context);
}
