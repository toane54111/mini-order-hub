package com.demo.order;

/**
 * Lightweight placeholder for order fraud risk scoring.
 */
public class FraudDetector {

    public int assessRiskScore(Order order) {
        return (int) Math.min(10, Math.floor(order.subtotal() / 500.0));
    }
}
