package com.carservice.service;

import com.carservice.dto.request.BookingRequest;
import com.carservice.dto.response.ServiceRequestResponse;
import com.carservice.dto.response.VehicleResponse;
import com.carservice.enums.ServicePackageTier;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.exception.UnauthorizedAccessException;
import com.carservice.model.ServiceRequest;
import com.carservice.model.Vehicle;
import com.carservice.patterns.abstractfactory.BasicServicePackageFactory;
import com.carservice.patterns.abstractfactory.PremiumServicePackageFactory;
import com.carservice.patterns.abstractfactory.ServicePackageBundle;
import com.carservice.patterns.abstractfactory.ServicePackageFactory;
import com.carservice.patterns.abstractfactory.StandardServicePackageFactory;
import com.carservice.patterns.factory.ServiceFactoryRegistry;
import com.carservice.patterns.observer.AuditLogObserver;
import com.carservice.patterns.observer.CustomerNotificationObserver;
import com.carservice.patterns.observer.PaymentTriggerObserver;
import com.carservice.patterns.observer.ServiceRequestEvent;
import com.carservice.repository.ServiceRequestRepository;
import com.carservice.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceBookingService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final VehicleRepository vehicleRepository;
    private final ServiceFactoryRegistry serviceFactoryRegistry;
    private final BasicServicePackageFactory basicFactory;
    private final StandardServicePackageFactory standardFactory;
    private final PremiumServicePackageFactory premiumFactory;
    private final CustomerNotificationObserver customerNotificationObserver;
    private final PaymentTriggerObserver paymentTriggerObserver;
    private final AuditLogObserver auditLogObserver;

    @Transactional
    public ServiceRequestResponse book(BookingRequest request, Long customerId) {
        // Validate vehicle ownership
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + request.getVehicleId()));

        if (!vehicle.getCustomer().getId().equals(customerId)) {
            throw new UnauthorizedAccessException("You do not own this vehicle");
        }

        // Factory Method — create the service instance (validates service type exists)
        serviceFactoryRegistry.getFactory(request.getServiceType()).createService();

        // Abstract Factory — get tier-matched inspection and cleaning products
        ServicePackageFactory packageFactory = resolvePackageFactory(request.getServicePackage());
        ServicePackageBundle bundle = packageFactory.getProductBundle();

        // Build and persist the service request
        ServiceRequest serviceRequest = ServiceRequest.builder()
                .customer(vehicle.getCustomer())
                .vehicle(vehicle)
                .serviceType(request.getServiceType())
                .servicePackage(request.getServicePackage())
                .inspectionProduct(bundle.getInspectionName())
                .cleaningProduct(bundle.getCleaningName())
                .scheduledDate(request.getScheduledDate())
                .build();

        ServiceRequest saved = serviceRequestRepository.save(serviceRequest);

        // Observer — fire pipeline: the status starts as PENDING (creation event)
        fireObservers(saved, null, saved.getStatus());

        return toResponse(saved);
    }

    public List<ServiceRequestResponse> getMyRequests(Long customerId) {
        return serviceRequestRepository.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ServiceRequestResponse> getAllRequests() {
        return serviceRequestRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceRequestResponse getById(Long id) {
        ServiceRequest sr = serviceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found: " + id));
        return toResponse(sr);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private ServicePackageFactory resolvePackageFactory(ServicePackageTier tier) {
        return switch (tier) {
            case BASIC -> basicFactory;
            case STANDARD -> standardFactory;
            case PREMIUM -> premiumFactory;
        };
    }

    void fireObservers(ServiceRequest sr, com.carservice.enums.ServiceStatus oldStatus, com.carservice.enums.ServiceStatus newStatus) {
        // Use PENDING as old status for creation events
        com.carservice.enums.ServiceStatus from = (oldStatus != null) ? oldStatus : newStatus;
        ServiceRequestEvent event = new ServiceRequestEvent(sr, from, newStatus);
        customerNotificationObserver.update(event);
        paymentTriggerObserver.update(event);
        auditLogObserver.update(event);
    }

    ServiceRequestResponse toResponse(ServiceRequest sr) {
        VehicleResponse vehicleResponse = VehicleResponse.builder()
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
                .vehicle(vehicleResponse)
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
    }
}
