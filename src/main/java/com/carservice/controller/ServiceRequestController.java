package com.carservice.controller;

import com.carservice.dto.request.ApprovalRequest;
import com.carservice.dto.request.BookingRequest;
import com.carservice.dto.request.StatusUpdateRequest;
import com.carservice.dto.response.ApiResponse;
import com.carservice.dto.response.ServiceRequestResponse;
import com.carservice.service.ApprovalService;
import com.carservice.service.ServiceBookingService;
import com.carservice.service.StatusUpdateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceBookingService bookingService;
    private final ApprovalService approvalService;
    private final StatusUpdateService statusUpdateService;

    /** POST /api/service-requests — CUSTOMER books a new service */
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ServiceRequestResponse>> book(
            @Valid @RequestBody BookingRequest request,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        ServiceRequestResponse response = bookingService.book(request, customerId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Service request created", response));
    }

    /** GET /api/service-requests/my — CUSTOMER sees their own requests */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<List<ServiceRequestResponse>>> getMyRequests(Authentication auth) {
        Long customerId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(200, "Your service requests",
                bookingService.getMyRequests(customerId)));
    }

    /** GET /api/service-requests — SERVICE_ADVISOR sees all requests */
    @GetMapping
    @PreAuthorize("hasRole('SERVICE_ADVISOR') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<ServiceRequestResponse>>> getAllRequests() {
        return ResponseEntity.ok(ApiResponse.success(200, "All service requests",
                bookingService.getAllRequests()));
    }

    /** GET /api/service-requests/{id} — any authenticated user */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceRequestResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(200, "Service request found",
                bookingService.getById(id)));
    }

    /** POST /api/service-requests/{id}/approve — SERVICE_ADVISOR approves */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('SERVICE_ADVISOR')")
    public ResponseEntity<ApiResponse<ServiceRequestResponse>> approve(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalRequest request,
            Authentication auth) {

        Long advisorId = (Long) auth.getPrincipal();
        ServiceRequestResponse response = approvalService.approve(id, request.getEstimatedCost(), advisorId);
        return ResponseEntity.ok(ApiResponse.success(200, "Service request approved", response));
    }

    /** POST /api/service-requests/{id}/reject — SERVICE_ADVISOR rejects */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('SERVICE_ADVISOR')")
    public ResponseEntity<ApiResponse<ServiceRequestResponse>> reject(
            @PathVariable Long id,
            Authentication auth) {

        Long advisorId = (Long) auth.getPrincipal();
        ServiceRequestResponse response = approvalService.reject(id, advisorId);
        return ResponseEntity.ok(ApiResponse.success(200, "Service request rejected", response));
    }

    /** PUT /api/service-requests/{id}/status — SERVICE_ADVISOR updates status */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('SERVICE_ADVISOR')")
    public ResponseEntity<ApiResponse<ServiceRequestResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication auth) {

        Long advisorId = (Long) auth.getPrincipal();
        ServiceRequestResponse response = statusUpdateService.updateStatus(id, request.getNewStatus(), advisorId);
        return ResponseEntity.ok(ApiResponse.success(200, "Status updated", response));
    }
}
