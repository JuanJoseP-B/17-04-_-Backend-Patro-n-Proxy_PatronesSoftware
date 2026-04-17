package com.example.monitoring.metrics.dto;

import java.util.List;

/**
 * Full metrics payload for REST consumers (e.g. frontend dashboards).
 */
public record MonitoringSnapshot(
        List<ServiceMetrics> services,
        long generatedAtEpochMs
) {
}
