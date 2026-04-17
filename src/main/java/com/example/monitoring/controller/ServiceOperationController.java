package com.example.monitoring.controller;

import com.example.monitoring.interfaces.ServiceInterface;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Invokes proxied services for manual or integration tests (triggers metrics).
 */
@RestController
@RequestMapping(path = "/api/services", produces = MediaType.APPLICATION_JSON_VALUE)
public class ServiceOperationController {

    private final Map<String, ServiceInterface> byName;

    public ServiceOperationController(
            @Qualifier("inventoryServiceProxy") ServiceInterface inventory,
            @Qualifier("orderServiceProxy") ServiceInterface orders,
            @Qualifier("paymentServiceProxy") ServiceInterface payments
    ) {
        this.byName = Map.of(
                "inventory", inventory,
                "orders", orders,
                "payments", payments
        );
    }

    @PostMapping("/{serviceName}/operations")
    public Map<String, String> run(
            @PathVariable String serviceName,
            @RequestParam(defaultValue = "defaultOp") String operationName
    ) {
        ServiceInterface svc = byName.get(serviceName.toLowerCase());
        if (svc == null) {
            return Map.of("error", "unknown service: " + serviceName,
                    "known", byName.keySet().stream().sorted().collect(Collectors.joining(",")));
        }
        String result = svc.executeOperation(operationName);
        return Map.of(
                "service", svc.getServiceName(),
                "operation", operationName,
                "result", result
        );
    }
}
