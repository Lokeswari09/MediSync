package com.medisync;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight unauthenticated liveness endpoint for monitoring and health probes.
 */
@RestController
public class HealthController {

    private final String version;

    public HealthController(@Value("${info.app.version:unknown}") String version) {
        this.version = version;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "UP",
            "service", "medisync",
            "version", version,
            "uptimeSeconds", ManagementFactory.getRuntimeMXBean().getUptime() / 1000,
            "timestamp", Instant.now().toString()
        );
    }
}
