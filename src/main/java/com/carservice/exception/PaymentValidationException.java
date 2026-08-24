package com.carservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a payment request fails a business-rule validation.
 * Maps to HTTP 400 Bad Request.
 *
 * Example: attempting to pay for a non-COMPLETED service request,
 * duplicate payment, or zero/negative amount.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PaymentValidationException extends RuntimeException {

    public PaymentValidationException(String message) {
        super(message);
    }
}
