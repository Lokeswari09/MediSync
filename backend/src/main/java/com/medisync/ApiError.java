package com.medisync;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized JSON error payload returned by the REST API.
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
