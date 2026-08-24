package com.carservice.service;

import com.carservice.dto.request.VehicleRequest;
import com.carservice.dto.response.VehicleResponse;
import com.carservice.exception.DuplicateResourceException;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.exception.UnauthorizedAccessException;
import com.carservice.model.User;
import com.carservice.model.Vehicle;
import com.carservice.repository.UserRepository;
import com.carservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request, Long customerId) {
        if (vehicleRepository.existsByCustomerIdAndLicensePlate(customerId, request.getLicensePlate())) {
            throw new DuplicateResourceException(
                    "Vehicle with license plate '" + request.getLicensePlate() + "' already registered for this customer");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerId));

        Vehicle vehicle = Vehicle.builder()
                .customer(customer)
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .licensePlate(request.getLicensePlate())
                .build();

        return toResponse(vehicleRepository.save(vehicle));
    }

    public List<VehicleResponse> getMyVehicles(Long customerId) {
        return vehicleRepository.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public VehicleResponse updateVehicle(Long vehicleId, VehicleRequest request, Long customerId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + vehicleId));

        if (!vehicle.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("You do not own this vehicle");
        }

        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setLicensePlate(request.getLicensePlate());

        return toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void deleteVehicle(Long vehicleId, Long customerId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + vehicleId));

        if (!vehicle.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("You do not own this vehicle");
        }

        vehicleRepository.delete(vehicle);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private VehicleResponse toResponse(Vehicle v) {
        return VehicleResponse.builder()
                .id(v.getId())
                .customerId(v.getCustomer().getId())
                .customerName(v.getCustomer().getFullName())
                .make(v.getMake())
                .model(v.getModel())
                .year(v.getYear())
                .licensePlate(v.getLicensePlate())
                .createdAt(v.getCreatedAt())
                .build();
    }
}
