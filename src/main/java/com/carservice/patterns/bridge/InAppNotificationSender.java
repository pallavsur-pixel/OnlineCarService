package com.carservice.patterns.bridge;

import com.carservice.model.Notification;
import com.carservice.model.User;
import com.carservice.repository.NotificationRepository;
import com.carservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Bridge Pattern - Concrete Implementor A.
 *
 * Delivers notifications by persisting a {@link Notification} record to the
 * database, making it visible in the customer's in-app notification list.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InAppNotificationSender implements NotificationSender {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public void send(Long customerId, String message) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cannot send notification — customer not found: " + customerId));

        Notification notification = Notification.builder()
                .customer(customer)
                .message(message)
                .type("IN_APP")
                .build();

        notificationRepository.save(notification);
        log.info("In-app notification saved for customer #{}: {}", customerId, message);
    }
}
