package com.carservice.patterns.bridge;

/**
 * Bridge Pattern - Implementor interface.
 *
 * Defines the delivery mechanism contract. Concrete implementors
 * (InAppNotificationSender, EmailNotificationSender) decide HOW a message
 * is delivered, completely independently of WHAT message is sent.
 *
 * This is the "implementation" side of the bridge.
 */
public interface NotificationSender {

    /**
     * Sends a notification message to the given customer.
     *
     * @param customerId the ID of the recipient customer
     * @param message    the formatted message to deliver
     */
    void send(Long customerId, String message);
}
