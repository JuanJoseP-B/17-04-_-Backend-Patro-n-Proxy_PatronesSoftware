package com.example.monitoring.services;

import com.example.monitoring.interfaces.ServiceInterface;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Real inventory domain logic (would integrate with DB or external API).
 */
public class InventoryService implements ServiceInterface {

    @Override
    public String executeOperation(String operationName) {
        simulateWork();
        return "inventory:" + operationName + ":ok";
    }

    @Override
    public String getServiceName() {
        return "inventory";
    }

    private static void simulateWork() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(5, 35));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted", e);
        }
    }
}
