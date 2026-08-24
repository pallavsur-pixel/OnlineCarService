package com.carservice.patterns.observer;

import com.carservice.patterns.bridge.EmailNotificationSender;
import com.carservice.patterns.bridge.InAppNotificationSender;
import com.carservice.patterns.bridge.ServiceStatusNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Observer Pattern - Concrete Observer 1.
 *
 * Reacts to every status change by sending a status-update notification
 * to the customer via BOTH delivery channels (Bridge pattern):
 *   - In-app  → persists a Notification record in the database
 *   - Email   → logs a simulated email at INFO level
 *
 * Note: the Bridge's ServiceStatusNotification handles message formatting;
 * this observer only decides WHEN and to WHOM notifications go.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerNotificationObserver implements ServiceRequestObserver {

    private final InAppNotificationSender inAppSender;
    private final EmailNotificationSender emailSender;

    @Override
    public void update(ServiceRequestEvent event) {
        Long customerId = event.getServiceRequest().getCustomer().getId();
        String newStatus = event.getNewStatus().name();

        log.debug("CustomerNotificationObserver: notifying customer #{} of status change to {}",
                customerId, newStatus);

        // Reuse Bridge pattern — send via in-app channel
        new ServiceStatusNotification(inAppSender).notify(customerId, newStatus);

        // Reuse Bridge pattern — send via email channel
        new ServiceStatusNotification(emailSender).notify(customerId, newStatus);
    }
}
