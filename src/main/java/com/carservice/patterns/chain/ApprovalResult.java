package com.carservice.patterns.chain;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Chain of Responsibility Pattern - Result value object.
 * Returned by each handler to communicate who approved the request.
 */
@Getter
@AllArgsConstructor
public class ApprovalResult {

    private final boolean approved;
    private final String approvedBy;
    private final String message;

    public static ApprovalResult approved(String handlerName) {
        return new ApprovalResult(true, handlerName,
                "Approved by " + handlerName);
    }
}
