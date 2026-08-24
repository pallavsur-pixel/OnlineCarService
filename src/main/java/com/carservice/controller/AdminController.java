package com.carservice.controller;

import com.carservice.dto.response.*;
import com.carservice.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllCustomers() {
        return ResponseEntity.ok(ApiResponse.success(200, "All customers", adminService.getAllCustomers()));
    }

    @GetMapping("/vehicles")
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getAllVehicles() {
        return ResponseEntity.ok(ApiResponse.success(200, "All vehicles", adminService.getAllVehicles()));
    }

    @GetMapping("/service-requests")
    public ResponseEntity<ApiResponse<List<ServiceRequestResponse>>> getAllServiceRequests() {
        return ResponseEntity.ok(ApiResponse.success(200, "All service requests", adminService.getAllServiceRequests()));
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.success(200, "All payments", adminService.getAllPayments()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(200, "Statistics", adminService.getStats()));
    }
}
