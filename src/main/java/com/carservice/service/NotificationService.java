package com.carservice.service;

import com.carservice.dto.response.NotificationResponse;
import com.carservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /** Returns all notifications for a customer, newest first. */
    public List<NotificationResponse> getMyNotifications(Long customerId) {
        return notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .customerId(n.getCustomer().getId())
                        .message(n.getMessage())
                        .type(n.getType())
                        .createdAt(n.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}
