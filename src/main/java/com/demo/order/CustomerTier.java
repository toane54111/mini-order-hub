package com.demo.order;

/**
 * Customer loyalty tiers governing pricing discounts and shipping perks.
 */
public enum CustomerTier {

    STANDARD(0.00, 150.0),
    SILVER(0.05, 100.0),
    GOLD(0.10, 60.0),
    PLATINUM(0.15, 0.0);

    private final double discountRate;
    private final double freeShippingThreshold;

    CustomerTier(double discountRate, double freeShippingThreshold) {
        this.discountRate = discountRate;
        this.freeShippingThreshold = freeShippingThreshold;
    }

    public double getDiscountRate() {
        return discountRate;
    }

    public double getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public boolean qualifiesForFreeShipping(double subtotal) {
        return subtotal >= freeShippingThreshold;
    }
}
