package com.carservice.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Uniform error-response envelope returned by GlobalExceptionHandler.
 *
 * Fields:
 *   status    — HTTP status code (e.g. 404, 409)
 *   message   — human-readable error description
 *   data      — optional extra payload (e.g. allowedNext statuses); null otherwise
 *   timestamp — when the error occurred
 *
 * Note: Task 13 defines the full ApiResponse<T> DTO used by controllers.
 * This class covers the error path only.
 */
@Getter
@AllArgsConstructor
public class ApiErrorResponse {

    private final int status;
    private final String message;
    private final Object data;
    private final LocalDateTime timestamp;

    /** Convenience factory for errors with no extra data payload. */
    public static ApiErrorResponse of(int status, String message) {
        return new ApiErrorResponse(status, message, null, LocalDateTime.now());
    }

    /** Convenience factory for errors that carry extra context (e.g. allowedNext). */
    public static ApiErrorResponse of(int status, String message, Object data) {
        return new ApiErrorResponse(status, message, data, LocalDateTime.now());
    }
}
