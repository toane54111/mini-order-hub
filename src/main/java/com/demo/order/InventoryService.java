package com.demo.order;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks primary and backup warehouse stock with reservation tracking.
 */
public class InventoryService {

    private final Map<String, Integer> primaryStock = new HashMap<>();
    private final Map<String, Integer> backupStock = new HashMap<>();
    private final Map<String, Integer> reservedByOrder = new HashMap<>();

    public void addStock(String sku, int units) {
        primaryStock.merge(sku, Math.max(0, units), Integer::sum);
    }

    public void addBackupStock(String sku, int units) {
        backupStock.merge(sku, Math.max(0, units), Integer::sum);
    }

    public int availableUnits(String sku) {
        return primaryStock.getOrDefault(sku, 0) + backupStock.getOrDefault(sku, 0);
    }

    public boolean reserveForOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            if (availableUnits(item.getSku()) < item.getQuantity()) {
                return false;
            }
        }
        int totalReserved = 0;
        for (OrderItem item : order.getItems()) {
            deductStock(item.getSku(), item.getQuantity());
            totalReserved += item.getQuantity();
        }
        reservedByOrder.put(order.getOrderId(), totalReserved);
        return true;
    }

    private void deductStock(String sku, int quantity) {
        int fromPrimary = Math.min(primaryStock.getOrDefault(sku, 0), quantity);
        primaryStock.merge(sku, -fromPrimary, Integer::sum);
        int remaining = quantity - fromPrimary;
        if (remaining > 0) {
            backupStock.merge(sku, -remaining, Integer::sum);
        }
    }
}
