package com.demo.order;

/**
 * Coordinates order validation, warehouse routing, cancellation compensation,
 * pricing policy evaluation, and notifications.
 */
public class OrderService {

    private final InventoryService inventoryService;
    private final OrderPolicy pricingPolicy;
    private final ShippingCalculator shippingCalculator;
    private final TaxCalculator taxCalculator;
    private final NotificationDispatcher notificationDispatcher;

    public OrderService(
            InventoryService inventoryService,
            OrderPolicy pricingPolicy,
            ShippingCalculator shippingCalculator,
            TaxCalculator taxCalculator,
            NotificationDispatcher notificationDispatcher) {
        this.inventoryService = inventoryService;
        this.pricingPolicy = pricingPolicy;
        this.shippingCalculator = shippingCalculator;
        this.taxCalculator = taxCalculator;
        this.notificationDispatcher = notificationDispatcher;
    }

    public String processOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return "REJECTED_EMPTY";
        }
        double subtotal = order.subtotal();
        if (subtotal <= 0.0) {
            return "REJECTED_INVALID_AMOUNT";
        }
        String hub = inventoryService.selectWarehouse(order);
        if (!inventoryService.reserveForOrder(order)) {
            notificationDispatcher.dispatch(order, "OUT_OF_STOCK", subtotal);
            return "REJECTED_OUT_OF_STOCK";
        }
        double adjusted = Math.max(0.0, subtotal + pricingPolicy.computeAdjustment(order, subtotal));
        double shipping = shippingCalculator.calculateFee(order, adjusted);
        double tax = taxCalculator.calculateTax(order, adjusted);
        double total = adjusted + shipping + tax;
        String status = "BACKUP_HUB".equals(hub) ? "CONFIRMED_BACKUP" : "CONFIRMED";
        notificationDispatcher.dispatch(order, status, total);
        return status;
    }

    public boolean cancelOrder(Order order) {
        if (order == null || !inventoryService.releaseReservation(order)) {
            return false;
        }
        notificationDispatcher.dispatch(order, "CANCELLED", 0.0);
        return true;
    }
}
