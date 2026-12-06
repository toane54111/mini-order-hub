package com.demo.order;

import java.util.Set;

/**
 * Composite fraud risk engine evaluating order value, cross-border mismatch,
 * payment channel, account age, SKU category patterns, and chargeback history.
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
        String payment = order.getPaymentMethod() == null ? "UNKNOWN" : order.getPaymentMethod().toUpperCase();
        switch (payment) {
            case "CRYPTO", "PREPAID_CARD" -> score += 25;
            case "WIRE_TRANSFER" -> score += 14;
            case "VIRTUAL_WALLET" -> score += 8;
            default -> score += 0;
        }
        if (order.getAccountAgeDays() < 7 && (order.isExpedited() || subtotal >= 500.0)) {
            score += 20;
        } else if (order.getAccountAgeDays() < 30 && order.isExpedited()) {
            score += 10;
        }
        for (OrderItem item : order.getItems()) {
            String cat = item.getCategory();
            if ("GIFT_CARD".equalsIgnoreCase(cat) || "DIGITAL_VOUCHER".equalsIgnoreCase(cat)) {
                score += 18;
            } else if ("ELECTRONICS".equalsIgnoreCase(cat) && item.getUnitPrice() >= 800.0) {
                score += 12;
            }
            if (item.getQuantity() >= 8 && item.isFragile()) {
                score += 7;
            }
        }
        if (order.getPreviousChargebacks() >= 2) {
            score += 35;
        } else if (order.getPreviousChargebacks() == 1 && order.getAccountAgeDays() < 90) {
            score += 18;
        }
        if (order.getPromoCode() != null && !order.getPromoCode().isBlank() && order.getAccountAgeDays() < 3) {
            score += 9;
        }
        if (order.getCustomerTier() == CustomerTier.PLATINUM && order.getPreviousChargebacks() == 0) {
            score = Math.max(0, score - 12);
        }
        return Math.min(100, score);
    }

    public String classifyVerdict(Order order) {
        int score = assessRiskScore(order);
        if (score >= 75) {
            return "BLOCK";
        }
        if (score >= 55) {
            return "MANUAL_REVIEW";
        }
        return "APPROVE";
    }

    public boolean requiresManualReview(Order order) {
        return assessRiskScore(order) >= 55;
    }
}
