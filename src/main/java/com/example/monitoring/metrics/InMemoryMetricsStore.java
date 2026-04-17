package com.example.monitoring.metrics;

import com.example.monitoring.metrics.dto.AuditEntry;
import com.example.monitoring.metrics.dto.MonitoringSnapshot;
import com.example.monitoring.metrics.dto.ServiceMetrics;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory metrics; swap for Micrometer/DB in production.
 */
@Component
public class InMemoryMetricsStore implements MetricsRecorder {

    private static final int MAX_AUDIT_PER_SERVICE = 50;

    private final Map<String, ServiceStats> byService = new ConcurrentHashMap<>();

    @Override
    public void record(String serviceName, String operationName, long latencyMs, String auditPayload) {
        ServiceStats stats = byService.computeIfAbsent(serviceName, k -> new ServiceStats());
        stats.record(serviceName, operationName, latencyMs, auditPayload);
    }

    @Override
    public MonitoringSnapshot snapshot() {
        List<ServiceMetrics> list = byService.entrySet().stream()
                .map(e -> e.getValue().toMetrics(e.getKey()))
                .sorted(Comparator.comparing(ServiceMetrics::serviceName))
                .collect(Collectors.toCollection(ArrayList::new));
        return new MonitoringSnapshot(list, System.currentTimeMillis());
    }

    private static final class ServiceStats {
        private final LongAdder totalCalls = new LongAdder();
        private final AtomicLong sumLatencyMs = new AtomicLong();
        private final AtomicLong lastLatencyMs = new AtomicLong();
        private final CopyOnWriteArrayList<AuditEntry> recent = new CopyOnWriteArrayList<>();

        void record(String serviceName, String operationName, long latencyMs, String auditPayload) {
            totalCalls.increment();
            sumLatencyMs.addAndGet(latencyMs);
            lastLatencyMs.set(latencyMs);
            AuditEntry entry = new AuditEntry(
                    Instant.now(),
                    serviceName,
                    operationName,
                    latencyMs,
                    auditPayload
            );
            recent.add(entry);
            while (recent.size() > MAX_AUDIT_PER_SERVICE) {
                recent.remove(0);
            }
        }

        ServiceMetrics toMetrics(String serviceName) {
            long calls = totalCalls.sum();
            double avg = calls == 0 ? 0.0 : (double) sumLatencyMs.get() / calls;
            return new ServiceMetrics(
                    serviceName,
                    calls,
                    Math.round(avg * 100.0) / 100.0,
                    lastLatencyMs.get(),
                    0L,
                    new ArrayList<>(recent)
            );
        }
    }
}
