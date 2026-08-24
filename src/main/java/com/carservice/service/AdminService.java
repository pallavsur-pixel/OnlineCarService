package com.carservice.service;

import com.carservice.dto.response.*;
import com.carservice.enums.Role;
import com.carservice.enums.ServiceStatus;
import com.carservice.enums.ServiceType;
import com.carservice.repository.PaymentRepository;
import com.carservice.repository.ServiceRequestRepository;
import com.carservice.repository.UserRepository;
import com.carservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final PaymentRepository paymentRepository;

    public List<UserResponse> getAllCustomers() {
        return userRepository.findByRole(Role.CUSTOMER).stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .fullName(u.getFullName())
                        .email(u.getEmail())
                        .phone(u.getPhone())
                        .role(u.getRole())
                        .createdAt(u.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public List<VehicleResponse> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(v -> VehicleResponse.builder()
                        .id(v.getId())
                        .customerId(v.getCustomer().getId())
                        .customerName(v.getCustomer().getFullName())
                        .make(v.getMake())
                        .model(v.getModel())
                        .year(v.getYear())
                        .licensePlate(v.getLicensePlate())
                        .createdAt(v.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    public List<ServiceRequestResponse> getAllServiceRequests() {
        return serviceRequestRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(sr -> {
                    VehicleResponse vr = VehicleResponse.builder()
                            .id(sr.getVehicle().getId())
                            .customerId(sr.getVehicle().getCustomer().getId())
                            .customerName(sr.getVehicle().getCustomer().getFullName())
                            .make(sr.getVehicle().getMake())
                            .model(sr.getVehicle().getModel())
                            .year(sr.getVehicle().getYear())
                            .licensePlate(sr.getVehicle().getLicensePlate())
                            .createdAt(sr.getVehicle().getCreatedAt())
                            .build();
                    return ServiceRequestResponse.builder()
                            .id(sr.getId())
                            .customerId(sr.getCustomer().getId())
                            .customerName(sr.getCustomer().getFullName())
                            .vehicle(vr)
                            .serviceType(sr.getServiceType())
                            .servicePackage(sr.getServicePackage())
                            .inspectionProduct(sr.getInspectionProduct())
                            .cleaningProduct(sr.getCleaningProduct())
                            .estimatedCost(sr.getEstimatedCost())
                            .status(sr.getStatus())
                            .scheduledDate(sr.getScheduledDate())
                            .createdAt(sr.getCreatedAt())
                            .updatedAt(sr.getUpdatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(p -> PaymentResponse.builder()
                        .id(p.getId())
                        .serviceRequestId(p.getServiceRequest().getId())
                        .customerId(p.getCustomer().getId())
                        .serviceType(p.getServiceRequest().getServiceType())
                        .amount(p.getAmount())
                        .paidAt(p.getPaidAt())
                        .build())
                .collect(Collectors.toList());
    }

    public AdminStatsResponse getStats() {
        long totalCustomers = userRepository.findByRole(Role.CUSTOMER).size();
        BigDecimal totalRevenue = paymentRepository.sumAllAmounts();

        Map<ServiceStatus, Long> requestsByStatus = Arrays.stream(ServiceStatus.values())
                .collect(Collectors.toMap(
                        s -> s,
                        serviceRequestRepository::countByStatus));

        Map<ServiceType, Long> vehiclesByServiceType = Arrays.stream(ServiceType.values())
                .collect(Collectors.toMap(
                        t -> t,
                        serviceRequestRepository::countByServiceType));

        return AdminStatsResponse.builder()
                .totalCustomers(totalCustomers)
                .totalRevenue(totalRevenue)
                .requestsByStatus(requestsByStatus)
                .vehiclesByServiceType(vehiclesByServiceType)
                .build();
    }
}
