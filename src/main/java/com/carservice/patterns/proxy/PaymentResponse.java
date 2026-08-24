package com.carservice.patterns.proxy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Proxy Pattern - Response value object.
 * Returned by IPaymentService after a successful payment is processed.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long paymentId;
    private Long serviceRequestId;
    private Long customerId;
    private BigDecimal amount;
    private LocalDateTime paidAt;
}
