package com.demo.order;

import java.util.List;

/**
 * Core order aggregate carrying line items and customer tier context.
 */
public final class Order {

    private final String orderId;
    private final String customerId;
    private final CustomerTier customerTier;
    private final List<OrderItem> items;
    private final String countryCode;
    private final boolean expedited;

    public Order(
            String orderId,
            String customerId,
            CustomerTier customerTier,
            List<OrderItem> items,
            String countryCode,
            boolean expedited) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerTier = customerTier;
        this.items = List.copyOf(items);
        this.countryCode = countryCode;
        this.expedited = expedited;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public CustomerTier getCustomerTier() {
        return customerTier;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public boolean isExpedited() {
        return expedited;
    }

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
}
