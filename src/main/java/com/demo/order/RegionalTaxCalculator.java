package com.demo.order;

/**
 * Estimates destination sales tax, APAC/UK regional VAT, and high-value luxury duties.
 */
public class RegionalTaxCalculator {

    private static final double DEFAULT_RATE = 0.08;
    private static final double EU_VAT_RATE = 0.19;
    private static final double UK_VAT_RATE = 0.20;
    private static final double US_SALES_RATE = 0.07;
    private static final double APAC_GST_RATE = 0.10;
    private static final double LUXURY_THRESHOLD = 1200.0;
    private static final double LUXURY_SURCHARGE_RATE = 0.025;

    public double calculateTax(Order order, double taxableAmount) {
        if (taxableAmount <= 0.0) {
            return 0.0;
        }
        double rate = resolveTaxRate(order.getCountryCode());
        double tax = taxableAmount * rate;
        if (taxableAmount > LUXURY_THRESHOLD) {
            tax += (taxableAmount - LUXURY_THRESHOLD) * LUXURY_SURCHARGE_RATE;
        }
        return roundCurrency(tax);
    }

    public double resolveTaxRate(String countryCode) {
        if ("DE".equalsIgnoreCase(countryCode) || "FR".equalsIgnoreCase(countryCode)) {
            return EU_VAT_RATE;
        }
        if ("GB".equalsIgnoreCase(countryCode)) {
            return UK_VAT_RATE;
        }
        if ("US".equalsIgnoreCase(countryCode)) {
            return US_SALES_RATE;
        }
        if ("JP".equalsIgnoreCase(countryCode) || "AU".equalsIgnoreCase(countryCode)) {
            return APAC_GST_RATE;
        }
        return DEFAULT_RATE;
    }

    public boolean appliesLuxuryDuty(double taxableAmount) {
        return taxableAmount > LUXURY_THRESHOLD;
    }

    private double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
