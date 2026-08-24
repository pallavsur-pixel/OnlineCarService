package com.carservice.service;

import com.carservice.dto.response.ServiceRequestResponse;
import com.carservice.enums.ServiceStatus;
import com.carservice.exception.InvalidStatusTransitionException;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.model.ServiceRequest;
import com.carservice.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class StatusUpdateService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final ServiceBookingService bookingService; // reuse toResponse + fireObservers

    @Transactional
    public ServiceRequestResponse updateStatus(Long requestId, ServiceStatus newStatus, Long advisorId) {
        ServiceRequest sr = serviceRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found: " + requestId));

        ServiceStatus currentStatus = sr.getStatus();
        Set<ServiceStatus> allowed = currentStatus.getAllowedNext();

        if (!allowed.contains(newStatus)) {
            throw new InvalidStatusTransitionException(currentStatus, newStatus, allowed);
        }

        sr.setStatus(newStatus);
        ServiceRequest saved = serviceRequestRepository.save(sr);

        bookingService.fireObservers(saved, currentStatus, newStatus);
        return bookingService.toResponse(saved);
    }
}
