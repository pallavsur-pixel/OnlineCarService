package com.carservice.patterns.proxy;

import com.carservice.enums.ServiceStatus;
import com.carservice.exception.PaymentValidationException;
import com.carservice.model.ServiceRequest;
import com.carservice.model.User;
import com.carservice.repository.PaymentRepository;
import com.carservice.repository.ServiceRequestRepository;
import com.carservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Proxy Pattern - Proxy.
 *
 * Sits in front of RealPaymentService and enforces five preconditions
 * before any payment is created.
 *
 * Preconditions:
 * 1. Customer exists
 * 2. ServiceRequest exists
 * 3. ServiceRequest status == COMPLETED
 * 4. No duplicate payment exists for this ServiceRequest
 * 5. Amount > 0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceProxy implements IPaymentService {

    private final RealPaymentService realPaymentService;
    private final UserRepository userRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final PaymentRepository paymentRepository;

    @Override
    public PaymentResponse processPayment(
            Long customerId,
            Long serviceRequestId,
            BigDecimal amount) {

        // Check 1: customer must exist
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new PaymentValidationException(
                        "Payment rejected — customer not found: " + customerId
                ));

        // Check 2: service request must exist
        ServiceRequest serviceRequest = serviceRequestRepository
                .findById(serviceRequestId)
                .orElseThrow(() -> new PaymentValidationException(
                        "Payment rejected — service request not found: "
                                + serviceRequestId
                ));

        // Check 3: service request must be COMPLETED
        if (serviceRequest.getStatus() != ServiceStatus.COMPLETED) {
            throw new PaymentValidationException(
                    "Payment rejected — service request #"
                            + serviceRequestId
                            + " is not COMPLETED (current status: "
                            + serviceRequest.getStatus()
                            + ")"
            );
        }

        // Check 4: no duplicate payment for this service request
        if (paymentRepository.existsByServiceRequestId(serviceRequestId)) {
            throw new PaymentValidationException(
                    "Payment rejected — a payment already exists for service request #"
                            + serviceRequestId
            );
        }

        // Check 5: amount must be positive
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentValidationException(
                    "Payment rejected — amount must be greater than zero (received: "
                            + amount
                            + ")"
            );
        }

        log.info(
                "PaymentServiceProxy: all preconditions passed for serviceRequest={}, customer={}, amount={}",
                serviceRequestId,
                customerId,
                amount
        );

        // All checks passed — delegate to the real service
        return realPaymentService.processPayment(
                customerId,
                serviceRequestId,
                amount
        );
    }
}