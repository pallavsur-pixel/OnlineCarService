package com.carservice.patterns.proxy;

import com.carservice.model.Payment;
import com.carservice.model.ServiceRequest;
import com.carservice.model.User;
import com.carservice.repository.PaymentRepository;
import com.carservice.repository.ServiceRequestRepository;
import com.carservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Proxy Pattern - Real Subject.
 * Performs the actual payment persistence. It trusts that all preconditions
 * have already been validated by PaymentServiceProxy before this is called.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RealPaymentService implements IPaymentService {

    private final PaymentRepository paymentRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(Long customerId, Long serviceRequestId, BigDecimal amount) {
        // These lookups are safe here — proxy has already verified they exist
        ServiceRequest serviceRequest = serviceRequestRepository.findById(serviceRequestId)
                .orElseThrow(() -> new IllegalStateException("ServiceRequest not found: " + serviceRequestId));

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalStateException("User not found: " + customerId));

        Payment payment = Payment.builder()
                .serviceRequest(serviceRequest)
                .customer(customer)
                .amount(amount)
                .build();

        Payment saved = paymentRepository.save(payment);

        log.info("Payment #{} persisted — serviceRequest={}, customer={}, amount={}",
                saved.getId(), serviceRequestId, customerId, amount);

        return PaymentResponse.builder()
                .paymentId(saved.getId())
                .serviceRequestId(serviceRequestId)
                .customerId(customerId)
                .amount(saved.getAmount())
                .paidAt(saved.getPaidAt())
                .build();
    }
}
