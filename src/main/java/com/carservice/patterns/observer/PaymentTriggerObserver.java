package com.carservice.patterns.observer;

import com.carservice.enums.ServiceStatus;
import com.carservice.patterns.bridge.InAppNotificationSender;
import com.carservice.patterns.bridge.PaymentNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Observer Pattern - Concrete Observer 2.
 *
 * Fires only when a service request reaches COMPLETED status.
 * Sends a payment-due notification in-app via the Bridge's PaymentNotification,
 * prompting the customer to proceed with payment.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentTriggerObserver implements ServiceRequestObserver {

    private final InAppNotificationSender inAppSender;

    @Override
    public void update(ServiceRequestEvent event) {
        if (event.getNewStatus() != ServiceStatus.COMPLETED) {
            return; // Only act when service reaches COMPLETED
        }

        Long customerId = event.getServiceRequest().getCustomer().getId();

        // Use estimated cost as the context if available, otherwise show generic message
        BigDecimal cost = event.getServiceRequest().getEstimatedCost();
        String context = (cost != null) ? "₹" + cost.toPlainString() : "the agreed amount";

        log.debug("PaymentTriggerObserver: service request #{} completed — notifying customer #{} to pay {}",
                event.getServiceRequest().getId(), customerId, context);

        // Reuse Bridge pattern — in-app payment reminder
        new PaymentNotification(inAppSender).notify(customerId, context);
    }
}
