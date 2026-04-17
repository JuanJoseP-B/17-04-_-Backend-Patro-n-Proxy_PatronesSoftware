package com.example.monitoring.services;

import com.example.monitoring.interfaces.ServiceInterface;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Real order domain logic (would integrate with DB or messaging).
 */
public class OrderService implements ServiceInterface {

    @Override
    public String executeOperation(String operationName) {
        simulateWork();
        return "orders:" + operationName + ":ok";
    }

    @Override
    public String getServiceName() {
        return "orders";
    }

    private static void simulateWork() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(8, 45));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted", e);
        }
    }
}
