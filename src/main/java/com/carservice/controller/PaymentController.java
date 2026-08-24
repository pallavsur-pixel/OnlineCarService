package com.carservice.controller;

import com.carservice.dto.request.PaymentRequest;
import com.carservice.dto.response.ApiResponse;
import com.carservice.dto.response.PaymentResponse;
import com.carservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {

    private final PaymentService paymentService;

    /** POST /api/payments — CUSTOMER submits a payment */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        PaymentResponse response = paymentService.processPayment(request, customerId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Payment processed successfully", response));
    }

    /** GET /api/payments/my — CUSTOMER retrieves their payment history */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(Authentication auth) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(200, "Payment history",
                paymentService.getMyPayments(customerId)));
    }

    /** GET /api/payments/{id} — CUSTOMER retrieves a specific payment (ownership enforced) */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long id,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(200, "Payment found",
                paymentService.getPaymentById(id, customerId)));
    }
}
