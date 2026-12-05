package com.demo.order;

/**
 * Evaluates transactional fraud risk score from order value and volume signals.
 */
public class FraudDetector {

    private static final double HIGH_AMOUNT_THRESHOLD = 1500.0;
    private static final double EXTREME_AMOUNT_THRESHOLD = 4000.0;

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
        return Math.min(100, score);
    }
}
