package com.demo.order;

/**
 * Pricing engine implementing tier discounts, volume rebates, and order caps.
 */
public class LegacyPricingService implements OrderPolicy {

    private static final double MIN_ORDER_TOTAL = 5.0;
    private static final double MAX_DISCOUNT_RATIO = 0.28;
    private static final int BULK_UNIT_THRESHOLD = 10;

    @Override
    public String policyName() {
        return "standard-pricing-v2";
    }

    @Override
    public boolean isApplicable(Order order) {
        return order != null && !order.getItems().isEmpty();
    }

    @Override
    public double computeAdjustment(Order order, double baseAmount) {
        if (!isApplicable(order) || baseAmount <= 0.0) {
            return 0.0;
        }
        double discount = baseAmount * order.getCustomerTier().getDiscountRate();
        if (order.totalUnits() >= BULK_UNIT_THRESHOLD) {
            discount += baseAmount * 0.04;
        }
        double maxAllowed = baseAmount * MAX_DISCOUNT_RATIO;
        double applied = Math.min(discount, maxAllowed);
        return -roundCurrency(applied);
    }

    public double calculateNetTotal(Order order) {
        double subtotal = order.subtotal();
        double adjustment = computeAdjustment(order, subtotal);
        double net = subtotal + adjustment;
        if (net < MIN_ORDER_TOTAL && subtotal > 0.0) {
            return MIN_ORDER_TOTAL;
        }
        return roundCurrency(net);
    }

    private double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
