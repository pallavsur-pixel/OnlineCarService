package com.carservice.patterns.chain;

import com.carservice.model.ServiceRequest;

import java.math.BigDecimal;

/**
 * Chain of Responsibility Pattern - Abstract Handler.
 * Each concrete handler checks the service cost against its threshold
 * and either handles the request or passes it to the next handler.
 */
public abstract class ApprovalHandler {

    protected ApprovalHandler nextHandler;

    /**
     * Sets the next handler in the chain and returns it (for fluent chaining).
     */
    public ApprovalHandler setNext(ApprovalHandler next) {
        this.nextHandler = next;
        return next;
    }

    /**
     * Handles the approval request for the given service request and estimated cost.
     * If this handler cannot handle it, it delegates to nextHandler.
     */
    public abstract ApprovalResult handle(ServiceRequest serviceRequest, BigDecimal estimatedCost);

    /**
     * Helper: passes the request to the next handler, or throws if chain is broken.
     */
    protected ApprovalResult passToNext(ServiceRequest serviceRequest, BigDecimal estimatedCost) {
        if (nextHandler != null) {
            return nextHandler.handle(serviceRequest, estimatedCost);
        }
        // Should never reach here if chain is built correctly
        throw new IllegalStateException("No handler available for cost: " + estimatedCost);
    }
}
