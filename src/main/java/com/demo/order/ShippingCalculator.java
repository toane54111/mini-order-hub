package com.demo.order;

/**
 * Calculates shipping charges with carrier selection, peak-season surcharges,
 * and high-value parcel insurance coverage.
 */
public class ShippingCalculator {

    private static final double BASE_DOMESTIC_FEE = 8.50;
    private static final double BASE_INTERNATIONAL_FEE = 22.00;
    private static final double PER_UNIT_HANDLING = 1.25;
    private static final double FRAGILE_SURCHARGE = 6.50;
    private static final double PEAK_SEASON_SURCHARGE = 4.00;
    private static final double INSURANCE_THRESHOLD = 800.0;
    private static final double INSURANCE_RATE = 0.015;
    private boolean peakSeasonActive;

    public void setPeakSeasonActive(boolean peakSeasonActive) {
        this.peakSeasonActive = peakSeasonActive;
    }

    public double calculateFee(Order order, double netSubtotal) {
        boolean freeEligible = order.getCustomerTier().qualifiesForFreeShipping(netSubtotal);
        if (freeEligible && !order.isExpedited()) {
            return 0.0;
        }
        double fee = isDomestic(order.getCountryCode()) ? BASE_DOMESTIC_FEE : BASE_INTERNATIONAL_FEE;
        fee += order.totalUnits() * PER_UNIT_HANDLING;
        if (order.isExpedited()) {
            fee += 15.00;
        }
        if (containsFragileItem(order)) {
            fee += FRAGILE_SURCHARGE;
        }
        if (peakSeasonActive && order.totalUnits() >= 5) {
            fee += PEAK_SEASON_SURCHARGE;
        }
        if (netSubtotal >= INSURANCE_THRESHOLD) {
            fee += netSubtotal * INSURANCE_RATE;
        }
        return roundCurrency(fee);
    }

    public String selectCarrierTier(Order order) {
        if (order.isExpedited() && !isDomestic(order.getCountryCode())) {
            return "AIR_EXPRESS";
        }
        if (order.isExpedited()) {
            return "NEXT_DAY_COURIER";
        }
        return containsFragileItem(order) ? "CAREFUL_GROUND" : "STANDARD_POST";
    }

    public boolean requiresParcelInsurance(Order order) {
        return order.subtotal() >= INSURANCE_THRESHOLD || containsFragileItem(order);
    }

    public boolean containsFragileItem(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.isFragile()) {
                return true;
            }
        }
        return false;
    }

    public boolean isDomestic(String countryCode) {
        return "VN".equalsIgnoreCase(countryCode) || "SG".equalsIgnoreCase(countryCode);
    }

    private double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
