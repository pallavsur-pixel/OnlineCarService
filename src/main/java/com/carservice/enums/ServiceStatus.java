package com.carservice.enums;

import java.util.EnumSet;
import java.util.Set;

public enum ServiceStatus {
    PENDING,
    APPROVED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /**
     * Returns the set of valid next statuses for the current status.
     * Terminal states (COMPLETED, CANCELLED) return an empty set.
     */
    public Set<ServiceStatus> getAllowedNext() {
        return switch (this) {
            case PENDING -> EnumSet.of(APPROVED, CANCELLED);
            case APPROVED -> EnumSet.of(IN_PROGRESS);
            case IN_PROGRESS -> EnumSet.of(COMPLETED);
            case COMPLETED -> EnumSet.noneOf(ServiceStatus.class);
            case CANCELLED -> EnumSet.noneOf(ServiceStatus.class);
        };
    }
}
