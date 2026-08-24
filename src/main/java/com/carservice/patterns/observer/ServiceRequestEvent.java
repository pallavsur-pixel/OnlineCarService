package com.carservice.patterns.observer;

import com.carservice.enums.ServiceStatus;
import com.carservice.model.ServiceRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Observer Pattern - Event value object.
 *
 * Carries the state change data that observers receive when notified.
 * Immutable — created once per status change and passed to all observers.
 */
@Getter
@AllArgsConstructor
public class ServiceRequestEvent {

    /** The service request whose status changed. */
    private final ServiceRequest serviceRequest;

    /** The status before the change. */
    private final ServiceStatus oldStatus;

    /** The status after the change. */
    private final ServiceStatus newStatus;
}
