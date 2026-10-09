package com.demo.order;

/**
 * Pricing engine implementing tier discounts, volume rebates, promo codes,
 * and loyalty caps.
 */
public class LegacyPricingService implements OrderPolicy {

    private static final double MIN_ORDER_TOTAL = 5.0;
    private static final double MAX_DISCOUNT_RATIO = 0.30;
    private static final int BULK_UNIT_THRESHOLD = 10;
    private final boolean seasonalCampaign;

    public LegacyPricingService(boolean seasonalCampaign) {
        this.seasonalCampaign = seasonalCampaign;
    }

    @Override
    public String policyName() {
        return "standard-pricing-v3";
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
        if ("SAVE10".equalsIgnoreCase(order.getPromoCode())) {
            discount += 10.0;
        } else if ("VIP20".equalsIgnoreCase(order.getPromoCode())) {
            discount += 20.0;
        }
        discount += order.getCustomerTier().seasonalLoyaltyBonus(baseAmount, seasonalCampaign);
        double maxAllowed = baseAmount * MAX_DISCOUNT_RATIO;
        return -roundCurrency(Math.min(discount, maxAllowed));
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
