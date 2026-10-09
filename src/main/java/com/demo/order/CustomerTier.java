package com.demo.order;

/**
 * Customer loyalty tiers governing pricing discounts, shipping perks,
 * and seasonal reward bonuses.
 */
public enum CustomerTier {

    STANDARD(0.00, 150.0, 1),
    SILVER(0.05, 100.0, 2),
    GOLD(0.10, 60.0, 3),
    PLATINUM(0.15, 0.0, 5);

    private final double discountRate;
    private final double freeShippingThreshold;
    private final int priorityRank;

    CustomerTier(double discountRate, double freeShippingThreshold, int priorityRank) {
        this.discountRate = discountRate;
        this.freeShippingThreshold = freeShippingThreshold;
        this.priorityRank = priorityRank;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public int getPriorityRank() {
        return priorityRank;
    }

    public boolean qualifiesForFreeShipping(double subtotal) {
        return subtotal >= freeShippingThreshold;
    }

    public double seasonalLoyaltyBonus(double subtotal, boolean seasonalCampaign) {
        if (!seasonalCampaign || subtotal < 80.0) {
            return 0.0;
        }
        if (this == PLATINUM) {
            return Math.min(45.0, subtotal * 0.06);
        }
        if (this == GOLD) {
            return Math.min(25.0, subtotal * 0.04);
        }
        return 0.0;
    }
}
