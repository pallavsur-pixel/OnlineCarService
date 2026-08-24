package com.carservice.patterns.chain;

import com.carservice.model.ServiceRequest;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Chain of Responsibility Pattern - Concrete Handler 3 (Terminal).
 * Handles all service requests with cost > ₹20,000.
 * Major repairs (engine overhaul, transmission) require Service Manager sign-off.
 */
@Slf4j
public class ServiceManagerHandler extends ApprovalHandler {

    @Override
    public ApprovalResult handle(ServiceRequest serviceRequest, BigDecimal estimatedCost) {
        log.info("ServiceManagerHandler approving request #{} with cost ₹{} (major repair)",
                serviceRequest.getId(), estimatedCost);
        return ApprovalResult.approved("Service Manager");
    }
}
