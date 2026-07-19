package com.demo.order;

/**
 * Immutable line item belonging to a customer order.
 */
public final class OrderItem {

    private final String sku;
    private final String category;
    private final int quantity;
    private final double unitPrice;
    private final boolean fragile;

    public OrderItem(String sku, String category, int quantity, double unitPrice, boolean fragile) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.sku = sku;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = Math.max(0.0, unitPrice);
        this.fragile = fragile;
    }

    public String getSku() {
        return sku;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public boolean isFragile() {
        return fragile;
    }

    public double lineTotal() {
        return unitPrice * quantity;
    }
}
