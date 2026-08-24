package com.carservice.controller;

import com.carservice.dto.request.VehicleRequest;
import com.carservice.dto.response.ApiResponse;
import com.carservice.dto.response.VehicleResponse;
import com.carservice.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> createVehicle(
            @Valid @RequestBody VehicleRequest request,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        VehicleResponse vehicle = vehicleService.createVehicle(request, customerId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Vehicle added successfully", vehicle));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleResponse>>> getMyVehicles(Authentication auth) {
        Long customerId = (Long) auth.getPrincipal();
        List<VehicleResponse> vehicles = vehicleService.getMyVehicles(customerId);
        return ResponseEntity.ok(ApiResponse.success(200, "Vehicles retrieved", vehicles));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleResponse>> updateVehicle(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequest request,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        VehicleResponse vehicle = vehicleService.updateVehicle(id, request, customerId);
        return ResponseEntity.ok(ApiResponse.success(200, "Vehicle updated successfully", vehicle));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVehicle(
            @PathVariable Long id,
            Authentication auth) {

        Long customerId = (Long) auth.getPrincipal();
        vehicleService.deleteVehicle(id, customerId);
        return ResponseEntity.ok(ApiResponse.success(200, "Vehicle deleted successfully", null));
    }
}
