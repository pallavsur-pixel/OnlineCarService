package com.carservice.service;

import com.carservice.dto.request.PaymentRequest;
import com.carservice.dto.response.PaymentResponse;
import com.carservice.enums.ServiceStatus;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.exception.UnauthorizedAccessException;
import com.carservice.model.Payment;
import com.carservice.patterns.observer.ServiceRequestEvent;
import com.carservice.patterns.proxy.IPaymentService;
import com.carservice.repository.PaymentRepository;
import com.carservice.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final IPaymentService paymentServiceProxy; // injected as PaymentServiceProxy bean
    private final PaymentRepository paymentRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final ServiceBookingService bookingService;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request, Long customerId) {
        // All precondition checks run inside the Proxy before RealPaymentService is called
        com.carservice.patterns.proxy.PaymentResponse proxyResponse =
                paymentServiceProxy.processPayment(customerId, request.getServiceRequestId(), request.getAmount());

        // Fire observer pipeline — COMPLETED status signals payment completion context
        var sr = serviceRequestRepository.findById(request.getServiceRequestId()).orElseThrow();
        ServiceRequestEvent event = new ServiceRequestEvent(sr, ServiceStatus.COMPLETED, ServiceStatus.COMPLETED);
        bookingService.fireObservers(sr, ServiceStatus.COMPLETED, ServiceStatus.COMPLETED);

        return PaymentResponse.builder()
                .id(proxyResponse.getPaymentId())
                .serviceRequestId(proxyResponse.getServiceRequestId())
                .customerId(proxyResponse.getCustomerId())
                .serviceType(sr.getServiceType())
                .amount(proxyResponse.getAmount())
                .paidAt(proxyResponse.getPaidAt())
                .build();
    }

    public List<PaymentResponse> getMyPayments(Long customerId) {
        return paymentRepository.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PaymentResponse getPaymentById(Long paymentId, Long customerId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        if (!payment.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("You do not have access to this payment");
        }
        return toResponse(payment);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
                .id(p.getId())
                .serviceRequestId(p.getServiceRequest().getId())
                .customerId(p.getCustomer().getId())
                .serviceType(p.getServiceRequest().getServiceType())
                .amount(p.getAmount())
                .paidAt(p.getPaidAt())
                .build();
    }
}
