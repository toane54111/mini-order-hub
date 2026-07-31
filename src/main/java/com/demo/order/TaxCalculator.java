package com.demo.order;

/**
 * Estimates applicable sales tax by destination country.
 */
public class TaxCalculator {

    private static final double DEFAULT_RATE = 0.08;
    private static final double EU_VAT_RATE = 0.19;
    private static final double US_SALES_RATE = 0.07;

    public double calculateTax(Order order, double taxableAmount) {
        if (taxableAmount <= 0.0) {
            return 0.0;
        }
        double rate = resolveTaxRate(order.getCountryCode());
        return roundCurrency(taxableAmount * rate);
    }

    public double resolveTaxRate(String countryCode) {
        if ("DE".equalsIgnoreCase(countryCode) || "FR".equalsIgnoreCase(countryCode)) {
            return EU_VAT_RATE;
        }
        if ("US".equalsIgnoreCase(countryCode)) {
            return US_SALES_RATE;
        }
        return DEFAULT_RATE;
    }

    private double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
