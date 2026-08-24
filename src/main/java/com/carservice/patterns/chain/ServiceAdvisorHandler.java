package com.carservice.patterns.chain;

import com.carservice.model.ServiceRequest;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Chain of Responsibility Pattern - Concrete Handler 1.
 * Handles service requests with estimated cost ≤ ₹5,000.
 * Routine jobs (oil change, minor checks) fall within this range.
 */
@Slf4j
public class ServiceAdvisorHandler extends ApprovalHandler {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000");

    @Override
    public ApprovalResult handle(ServiceRequest serviceRequest, BigDecimal estimatedCost) {
        if (estimatedCost.compareTo(THRESHOLD) <= 0) {
            log.info("ServiceAdvisorHandler approving request #{} with cost ₹{}",
                    serviceRequest.getId(), estimatedCost);
            return ApprovalResult.approved("Service Advisor");
        }
        log.info("ServiceAdvisorHandler: cost ₹{} exceeds ₹5,000 threshold — passing to next handler", estimatedCost);
        return passToNext(serviceRequest, estimatedCost);
    }
}
