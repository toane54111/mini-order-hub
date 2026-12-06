package com.demo.order;

/**
 * Pricing engine implementing tier discounts, volume rebates, promo codes,
 * expedited surcharge caps, loyalty rewards, and audit breakdown formatting.
 */
public class PricingService implements OrderPolicy {

    private static final double MIN_ORDER_TOTAL = 5.0;
    private static final double MAX_DISCOUNT_RATIO = 0.30;
    private static final double VIP_MAX_DISCOUNT_RATIO = 0.35;
    private static final int BULK_UNIT_THRESHOLD = 10;
    private final boolean seasonalCampaign;

    public PricingService(boolean seasonalCampaign) {
        this.seasonalCampaign = seasonalCampaign;
    }

    @Override
    public String policyName() {
        return "pricing-service-v5";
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
        double capRatio = order.getCustomerTier() == CustomerTier.PLATINUM
                ? VIP_MAX_DISCOUNT_RATIO
                : MAX_DISCOUNT_RATIO;
        double maxAllowed = baseAmount * capRatio;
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

    public double effectiveDiscountPercent(Order order) {
        double subtotal = order.subtotal();
        if (subtotal <= 0.0) {
            return 0.0;
        }
        return roundCurrency((Math.abs(computeAdjustment(order, subtotal)) / subtotal) * 100.0);
    }

    public String formatPricingSummary(Order order) {
        double net = calculateNetTotal(order);
        double pct = effectiveDiscountPercent(order);
        return policyName() + "|net=" + String.format("%.2f", net)
                + "|discountPct=" + String.format("%.1f", pct);
    }

    private double roundCurrency(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
