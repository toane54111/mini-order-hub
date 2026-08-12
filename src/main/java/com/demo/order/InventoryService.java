package com.demo.order;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks available SKU stock and manages order reservations.
 */
public class InventoryService {

    private final Map<String, Integer> primaryStock = new HashMap<>();

    public void addStock(String sku, int units) {
        primaryStock.merge(sku, Math.max(0, units), Integer::sum);
    }

    public int availableUnits(String sku) {
        return primaryStock.getOrDefault(sku, 0);
    }

    public boolean reserveForOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            if (availableUnits(item.getSku()) < item.getQuantity()) {
                return false;
            }
        }
        for (OrderItem item : order.getItems()) {
            primaryStock.merge(item.getSku(), -item.getQuantity(), Integer::sum);
        }
        return true;
    }
}
