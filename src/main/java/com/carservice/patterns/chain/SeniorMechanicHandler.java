package com.carservice.patterns.chain;

import com.carservice.model.ServiceRequest;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Chain of Responsibility Pattern - Concrete Handler 2.
 * Handles service requests with estimated cost ₹5,001–₹20,000.
 * Mid-range work (brake jobs, AC recharge, suspension) falls here.
 */
@Slf4j
public class SeniorMechanicHandler extends ApprovalHandler {

    private static final BigDecimal THRESHOLD = new BigDecimal("20000");

    @Override
    public ApprovalResult handle(ServiceRequest serviceRequest, BigDecimal estimatedCost) {
        if (estimatedCost.compareTo(THRESHOLD) <= 0) {
            log.info("SeniorMechanicHandler approving request #{} with cost ₹{}",
                    serviceRequest.getId(), estimatedCost);
            return ApprovalResult.approved("Senior Mechanic");
        }
        log.info("SeniorMechanicHandler: cost ₹{} exceeds ₹20,000 threshold — passing to Service Manager", estimatedCost);
        return passToNext(serviceRequest, estimatedCost);
    }
}
