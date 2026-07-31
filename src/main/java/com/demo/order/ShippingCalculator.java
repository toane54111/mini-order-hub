package com.demo.order;

/**
 * Calculates domestic and standard shipping charges for orders.
 */
public class ShippingCalculator {

    private static final double BASE_DOMESTIC_FEE = 8.50;
    private static final double PER_UNIT_HANDLING = 1.25;

    public double calculateFee(Order order, double netSubtotal) {
        if (order.getCustomerTier().qualifiesForFreeShipping(netSubtotal)) {
            return 0.0;
        }
        double fee = BASE_DOMESTIC_FEE + (order.totalUnits() * PER_UNIT_HANDLING);
        if (order.isExpedited()) {
            fee += 14.00;
        }
        return roundCurrency(fee);
    }

    public boolean isDomestic(String countryCode) {
        return "VN".equalsIgnoreCase(countryCode) || "SG".equalsIgnoreCase(countryCode);
    }

    private double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
