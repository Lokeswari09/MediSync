package com.medisync;

import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lightweight unauthenticated health endpoint for monitoring and probes.
 *
 * <p>Reports process liveness plus a short database round-trip so orchestrators
 * can distinguish "app running" from "app able to serve requests".
 */
@RestController
public class HealthController {

    private final String version;
    private final DataSource dataSource;

    public HealthController(
            @Value("${info.app.version:unknown}") String version,
            DataSource dataSource) {
        this.version = version;
        this.dataSource = dataSource;
    }

    @GetMapping("/api/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean databaseUp = databaseUp();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", databaseUp ? "UP" : "DEGRADED");
        body.put("service", "medisync");
        body.put("version", version);
        body.put("database", databaseUp ? "UP" : "DOWN");
        Runtime runtime = Runtime.getRuntime();
        long heapUsedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long heapMaxMb = runtime.maxMemory() / (1024 * 1024);
        body.put("uptimeSeconds", ManagementFactory.getRuntimeMXBean().getUptime() / 1000);
        body.put("heapUsedMb", heapUsedMb);
        body.put("heapMaxMb", heapMaxMb);
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity
            .status(databaseUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
            .body(body);
    }

    private boolean databaseUp() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (SQLException ex) {
            return false;
        }
    }
}
