package com.carservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Generic success-response envelope used by all controllers.
 *
 * Fields:
 *   status    — HTTP status code
 *   message   — human-readable description of the outcome
 *   data      — the actual response payload (can be any type T)
 *   timestamp — when the response was produced
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private int status;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    /** Convenience factory for successful responses. */
    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return new ApiResponse<>(status, message, data, LocalDateTime.now());
    }
}
