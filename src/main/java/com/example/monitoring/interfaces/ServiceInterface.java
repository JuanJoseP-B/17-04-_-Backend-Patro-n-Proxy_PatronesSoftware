package com.example.monitoring.interfaces;

/**
 * Contract for monitored domain services (Inventory, Orders, Payments).
 */
public interface ServiceInterface {

    /**
     * Runs a named business operation and returns a short result payload.
     */
    String executeOperation(String operationName);

    /**
     * Stable logical name for metrics and audit (e.g. "inventory").
     */
    String getServiceName();
}
