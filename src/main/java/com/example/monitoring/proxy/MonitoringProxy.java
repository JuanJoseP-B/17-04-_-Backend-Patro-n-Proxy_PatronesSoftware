package com.example.monitoring.proxy;

import com.example.monitoring.interfaces.ServiceInterface;
import com.example.monitoring.metrics.MetricsRecorder;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Proxy: lazy real service, latency measurement, simulated audit persistence.
 */
public class MonitoringProxy implements ServiceInterface {

    private final String serviceName;
    private final MetricsRecorder metricsRecorder;
    private final Supplier<ServiceInterface> realServiceSupplier;

    private volatile ServiceInterface delegate;

    public MonitoringProxy(
            String serviceName,
            MetricsRecorder metricsRecorder,
            Supplier<ServiceInterface> realServiceSupplier
    ) {
        this.serviceName = Objects.requireNonNull(serviceName);
        this.metricsRecorder = Objects.requireNonNull(metricsRecorder);
        this.realServiceSupplier = Objects.requireNonNull(realServiceSupplier);
    }

    @Override
    public String executeOperation(String operationName) {
        ServiceInterface target = resolveDelegate();
        long startNs = System.nanoTime();
        try {
            return target.executeOperation(operationName);
        } finally {
            long latencyMs = (System.nanoTime() - startNs) / 1_000_000L;
            String auditPayload = buildAuditPayload(operationName, latencyMs);
            metricsRecorder.record(serviceName, operationName, latencyMs, auditPayload);
        }
    }

    @Override
    public String getServiceName() {
        return serviceName;
    }

    /**
     * Lazy init: real service is created on first operation call.
     */
    private ServiceInterface resolveDelegate() {
        ServiceInterface local = delegate;
        if (local == null) {
            synchronized (this) {
                local = delegate;
                if (local == null) {
                    delegate = local = realServiceSupplier.get();
                }
            }
        }
        return local;
    }

    private String buildAuditPayload(String operationName, long latencyMs) {
        return String.format(
                "AUDIT service=%s op=%s latencyMs=%d status=RECORDED",
                serviceName,
                operationName,
                latencyMs
        );
    }
}
