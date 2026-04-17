package com.example.monitoring.config;

import com.example.monitoring.interfaces.ServiceInterface;
import com.example.monitoring.metrics.MetricsRecorder;
import com.example.monitoring.proxy.MonitoringProxy;
import com.example.monitoring.services.InventoryService;
import com.example.monitoring.services.OrderService;
import com.example.monitoring.services.PaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires proxied services (lazy real implementations via suppliers).
 */
@Configuration
public class MonitoringConfiguration {

    @Bean
    public ServiceInterface inventoryServiceProxy(MetricsRecorder metricsRecorder) {
        return new MonitoringProxy("inventory", metricsRecorder, InventoryService::new);
    }

    @Bean
    public ServiceInterface orderServiceProxy(MetricsRecorder metricsRecorder) {
        return new MonitoringProxy("orders", metricsRecorder, OrderService::new);
    }

    @Bean
    public ServiceInterface paymentServiceProxy(MetricsRecorder metricsRecorder) {
        return new MonitoringProxy("payments", metricsRecorder, PaymentService::new);
    }
}
