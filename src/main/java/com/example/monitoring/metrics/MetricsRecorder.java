package com.example.monitoring.metrics;

import com.example.monitoring.metrics.dto.MonitoringSnapshot;

/**
 * Records latency and audit events for proxied service calls.
 */
public interface MetricsRecorder {

    void record(String serviceName, String operationName, long latencyMs, String auditPayload);

    MonitoringSnapshot snapshot();
}
