package com.medisync;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized JSON error payload returned by the REST API.
 *
 * <p>{@code requestId} matches the {@code X-Request-Id} response header so a
 * client report can be joined with server logs.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String requestId,
        Map<String, String> fieldErrors) {
}
