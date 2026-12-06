package com.demo.order;

import java.util.Set;

/**
 * Evaluates transactional fraud risk score using order value, volume,
 * and cross-border geographic mismatch rules.
 */
public class FraudDetector {

    private static final double HIGH_AMOUNT_THRESHOLD = 1500.0;
    private static final double EXTREME_AMOUNT_THRESHOLD = 4000.0;
    private static final Set<String> ELEVATED_RISK_COUNTRIES = Set.of("NG", "RO", "UA", "VE");

    public int assessRiskScore(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return 0;
        }
        int score = 0;
        double subtotal = order.subtotal();
        if (subtotal >= EXTREME_AMOUNT_THRESHOLD) {
            score += 35;
        } else if (subtotal >= HIGH_AMOUNT_THRESHOLD) {
            score += 20;
        } else if (subtotal >= 750.0 && order.totalUnits() >= 6) {
            score += 12;
        }
        if (order.totalUnits() >= 15) {
            score += 15;
        }
        String shipping = order.getCountryCode();
        String billing = order.getBillingCountryCode();
        if (shipping != null && billing != null && !shipping.equalsIgnoreCase(billing)) {
            score += 18;
        }
        if (shipping != null && ELEVATED_RISK_COUNTRIES.contains(shipping.toUpperCase())) {
            score += 22;
        }
        return Math.min(100, score);
    }

    public boolean requiresManualReview(Order order) {
        return assessRiskScore(order) >= 55;
    }
}
