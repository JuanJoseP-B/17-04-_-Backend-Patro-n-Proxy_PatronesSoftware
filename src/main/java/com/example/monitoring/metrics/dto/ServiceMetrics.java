package com.example.monitoring.metrics.dto;

import java.util.List;

/**
 * Aggregated metrics for one logical service.
 */
public record ServiceMetrics(
        String serviceName,
        long totalCalls,
        double averageLatencyMs,
        long lastLatencyMs,
        long errorCount,
        List<AuditEntry> recentAuditEntries
) {
}
