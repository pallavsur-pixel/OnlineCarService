package com.carservice.patterns.proxy;

import java.math.BigDecimal;

/**
 * Proxy Pattern - Subject interface.
 * Both RealPaymentService and PaymentServiceProxy implement this interface,
 * so callers depend only on the abstraction.
 */
public interface IPaymentService {

    /**
     * Processes a payment for the given service request.
     *
     * @param customerId       the ID of the customer making the payment
     * @param serviceRequestId the ID of the service request being paid for
     * @param amount           the payment amount (must be > 0)
     * @return PaymentResponse containing the persisted payment details
     */
    PaymentResponse processPayment(Long customerId, Long serviceRequestId, BigDecimal amount);
}
