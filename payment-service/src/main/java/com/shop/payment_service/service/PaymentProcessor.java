package com.shop.payment_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class PaymentProcessor {

    private final double successRate;

    public PaymentProcessor(@Value("${payment.success-rate:0.8}") double successRate) {
        this.successRate = successRate;
    }

    public Result process(Long orderId, BigDecimal amount) {
        if (ThreadLocalRandom.current().nextDouble() < successRate) {
            return new Result(true, "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), null);
        }
        return new Result(false, null, "Payment declined by bank (simulated)");
    }

    public record Result(boolean success, String transactionRef, String failureReason) {}
}