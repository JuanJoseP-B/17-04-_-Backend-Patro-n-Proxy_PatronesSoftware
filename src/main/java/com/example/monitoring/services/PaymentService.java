package com.example.monitoring.services;

import com.example.monitoring.interfaces.ServiceInterface;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Real payment domain logic (would integrate with PSP or ledger).
 */
public class PaymentService implements ServiceInterface {

    @Override
    public String executeOperation(String operationName) {
        simulateWork();
        return "payments:" + operationName + ":ok";
    }

    @Override
    public String getServiceName() {
        return "payments";
    }

    private static void simulateWork() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(10, 60));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted", e);
        }
    }
}
