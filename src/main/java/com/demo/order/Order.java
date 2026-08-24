package com.demo.order;

import java.util.List;

/**
 * Core order aggregate carrying line items, customer context, payment channel,
 * and account history metadata used across downstream services.
 */
public final class Order {

    private final String orderId;
    private final String customerId;
    private final CustomerTier customerTier;
    private final List<OrderItem> items;
    private final String countryCode;
    private final String billingCountryCode;
    private final String paymentMethod;
    private final boolean expedited;
    private final int accountAgeDays;
    private final int previousChargebacks;
    private final String promoCode;

    public Order(
            String orderId,
            String customerId,
            CustomerTier customerTier,
            List<OrderItem> items,
            String countryCode,
            String billingCountryCode,
            String paymentMethod,
            boolean expedited,
            int accountAgeDays,
            int previousChargebacks,
            String promoCode) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerTier = customerTier;
        this.items = List.copyOf(items);
        this.countryCode = countryCode;
        this.billingCountryCode = billingCountryCode;
        this.paymentMethod = paymentMethod;
        this.expedited = expedited;
        this.accountAgeDays = accountAgeDays;
        this.previousChargebacks = previousChargebacks;
        this.promoCode = promoCode;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerId() { return customerId; }
    public CustomerTier getCustomerTier() { return customerTier; }
    public List<OrderItem> getItems() { return items; }
    public String getCountryCode() { return countryCode; }
    public String getBillingCountryCode() { return billingCountryCode; }
    public String getPaymentMethod() { return paymentMethod; }
    public boolean isExpedited() { return expedited; }
    public int getAccountAgeDays() { return accountAgeDays; }
    public int getPreviousChargebacks() { return previousChargebacks; }
    public String getPromoCode() { return promoCode; }

    public double subtotal() {
        double sum = 0.0;
        for (OrderItem item : items) {
            sum += item.lineTotal();
        }
        return sum;
    }

    public int totalUnits() {
        int units = 0;
        for (OrderItem item : items) {
            units += item.getQuantity();
        }
        return units;
    }

    public boolean hasHighValueItem(double threshold) {
        for (OrderItem item : items) {
            if (item.getUnitPrice() >= threshold) {
                return true;
            }
        }
        return false;
    }
}
