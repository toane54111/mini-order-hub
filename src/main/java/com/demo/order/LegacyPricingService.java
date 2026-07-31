package com.demo.order;

/**
 * Initial pricing engine implementing tier discounts and order caps.
 */
public class LegacyPricingService implements OrderPolicy {

    private static final double MIN_ORDER_TOTAL = 5.0;
    private static final double MAX_DISCOUNT_RATIO = 0.25;

    @Override
    public String policyName() {
        return "standard-pricing-v1";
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
        double tierDiscount = baseAmount * order.getCustomerTier().getDiscountRate();
        double maxAllowed = baseAmount * MAX_DISCOUNT_RATIO;
        double applied = Math.min(tierDiscount, maxAllowed);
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
