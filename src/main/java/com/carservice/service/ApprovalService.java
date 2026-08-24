package com.carservice.service;

import com.carservice.dto.response.ServiceRequestResponse;
import com.carservice.enums.ServiceStatus;
import com.carservice.exception.InvalidStatusTransitionException;
import com.carservice.exception.ResourceNotFoundException;
import com.carservice.model.ServiceRequest;
import com.carservice.patterns.chain.ApprovalChainBuilder;
import com.carservice.patterns.chain.ApprovalResult;
import com.carservice.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final ServiceBookingService bookingService; // reuse toResponse + fireObservers

    @Transactional
    public ServiceRequestResponse approve(Long requestId, BigDecimal estimatedCost, Long advisorId) {
        ServiceRequest sr = loadAndAssertStatus(requestId, ServiceStatus.PENDING);

        // Set estimated cost before running the chain
        sr.setEstimatedCost(estimatedCost);

        // Chain of Responsibility — determines which handler approved it
        ApprovalResult result = ApprovalChainBuilder.buildChain().handle(sr, estimatedCost);

        ServiceStatus oldStatus = sr.getStatus();
        sr.setStatus(ServiceStatus.APPROVED);
        ServiceRequest saved = serviceRequestRepository.save(sr);

        bookingService.fireObservers(saved, oldStatus, ServiceStatus.APPROVED);
        return bookingService.toResponse(saved);
    }

    @Transactional
    public ServiceRequestResponse reject(Long requestId, Long advisorId) {
        ServiceRequest sr = loadAndAssertStatus(requestId, ServiceStatus.PENDING);

        ServiceStatus oldStatus = sr.getStatus();
        sr.setStatus(ServiceStatus.CANCELLED);
        ServiceRequest saved = serviceRequestRepository.save(sr);

        bookingService.fireObservers(saved, oldStatus, ServiceStatus.CANCELLED);
        return bookingService.toResponse(saved);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private ServiceRequest loadAndAssertStatus(Long requestId, ServiceStatus required) {
        ServiceRequest sr = serviceRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found: " + requestId));

        if (sr.getStatus() != required) {
            throw new InvalidStatusTransitionException(
                    sr.getStatus(), required, EnumSet.of(required));
        }
        return sr;
    }
}
