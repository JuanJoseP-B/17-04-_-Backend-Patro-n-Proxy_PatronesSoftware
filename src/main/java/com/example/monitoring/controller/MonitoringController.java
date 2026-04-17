package com.example.monitoring.controller;

import com.example.monitoring.metrics.MetricsRecorder;
import com.example.monitoring.metrics.dto.MonitoringSnapshot;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes collected proxy metrics as JSON for real-time UI consumption.
 */
@RestController
@RequestMapping(path = "/api/monitoring", produces = MediaType.APPLICATION_JSON_VALUE)
public class MonitoringController {

    private final MetricsRecorder metricsRecorder;

    public MonitoringController(MetricsRecorder metricsRecorder) {
        this.metricsRecorder = metricsRecorder;
    }

    @GetMapping("/metrics")
    public MonitoringSnapshot metrics() {
        return metricsRecorder.snapshot();
    }
}
