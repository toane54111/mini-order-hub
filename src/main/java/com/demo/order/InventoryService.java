package com.demo.order;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages warehouse stock allocation, SLA capacity guards, risk holds,
 * hold clearance, and cancellation restock.
 */
public class InventoryService {

    private static final int MAX_BUNDLE_UNITS = 50;
    private final Map<String, Integer> primaryStock = new HashMap<>();
    private final Map<String, Integer> backupStock = new HashMap<>();
    private final Map<String, Integer> reservedByOrder = new HashMap<>();
    private final Set<String> backorderEligibleSkus = new HashSet<>();
    private final Set<String> lockedSkus = new HashSet<>();
    private final Set<String> heldForReviewOrders = new HashSet<>();

    public void addStock(String sku, int units) {
        primaryStock.merge(sku, Math.max(0, units), Integer::sum);
    }

    public void addBackupStock(String sku, int units) {
        backupStock.merge(sku, Math.max(0, units), Integer::sum);
    }

    public void allowBackorder(String sku) {
        backorderEligibleSkus.add(sku);
    }

    public void setSkuLocked(String sku, boolean locked) {
        if (locked) {
            lockedSkus.add(sku);
        } else {
            lockedSkus.remove(sku);
        }
    }

    public void markOrderHeldForReview(String orderId) {
        heldForReviewOrders.add(orderId);
    }

    public boolean clearReviewHold(String orderId) {
        return heldForReviewOrders.remove(orderId);
    }

    public boolean isOrderHeldForReview(String orderId) {
        return heldForReviewOrders.contains(orderId);
    }

    public int availableUnits(String sku) {
        return primaryStock.getOrDefault(sku, 0) + backupStock.getOrDefault(sku, 0);
    }

    public boolean reserveForOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            if (lockedSkus.contains(item.getSku())) {
                return false;
            }
            boolean enough = availableUnits(item.getSku()) >= item.getQuantity();
            if (!enough && !backorderEligibleSkus.contains(item.getSku())) {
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

    public boolean supportsExpeditedBundle(Order order) {
        if (!order.isExpedited()) {
            return true;
        }
        return order.totalUnits() <= MAX_BUNDLE_UNITS && "PRIMARY_HUB".equals(selectWarehouse(order));
    }

    public boolean releaseReservation(Order order) {
        if (order == null || !reservedByOrder.containsKey(order.getOrderId())) {
            return false;
        }
        for (OrderItem item : order.getItems()) {
            primaryStock.merge(item.getSku(), item.getQuantity(), Integer::sum);
        }
        reservedByOrder.remove(order.getOrderId());
        heldForReviewOrders.remove(order.getOrderId());
        return true;
    }

    public String selectWarehouse(Order order) {
        for (OrderItem item : order.getItems()) {
            if (primaryStock.getOrDefault(item.getSku(), 0) < item.getQuantity()) {
                return "BACKUP_HUB";
            }
        }
        return "PRIMARY_HUB";
    }

    private void deductStock(String sku, int quantity) {
        int fromPrimary = Math.min(primaryStock.getOrDefault(sku, 0), quantity);
        primaryStock.merge(sku, -fromPrimary, Integer::sum);
        int remaining = quantity - fromPrimary;
        if (remaining > 0) {
            int fromBackup = Math.min(backupStock.getOrDefault(sku, 0), remaining);
            backupStock.merge(sku, -fromBackup, Integer::sum);
        }
    }
}
