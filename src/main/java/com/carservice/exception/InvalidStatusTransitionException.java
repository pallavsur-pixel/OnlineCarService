package com.carservice.exception;

import com.carservice.enums.ServiceStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Set;

/**
 * Thrown when a status transition is not allowed by the business rules
 * defined in {@link ServiceStatus#getAllowedNext()}.
 * Maps to HTTP 400 Bad Request.
 *
 * Carries the set of valid next statuses so the API response can guide callers.
 *
 * Example: attempting to move a CANCELLED request to IN_PROGRESS.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidStatusTransitionException extends RuntimeException {

    private final Set<ServiceStatus> allowedNext;

    public InvalidStatusTransitionException(ServiceStatus current,
                                            ServiceStatus attempted,
                                            Set<ServiceStatus> allowedNext) {
        super("Cannot transition from " + current + " to " + attempted +
              ". Allowed next statuses: " + allowedNext);
        this.allowedNext = allowedNext;
    }

    public Set<ServiceStatus> getAllowedNext() {
        return allowedNext;
    }
}
