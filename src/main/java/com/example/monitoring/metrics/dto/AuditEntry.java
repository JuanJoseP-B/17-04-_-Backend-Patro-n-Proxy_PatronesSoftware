package com.example.monitoring.metrics.dto;

import java.time.Instant;

/**
 * Single simulated audit log row (would map to DB in production).
 */
public record AuditEntry(
        Instant timestamp,
        String serviceName,
        String operationName,
        long latencyMs,
        String message
) {
}
