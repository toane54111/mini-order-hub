package com.demo.order;

/**
 * Coordinates order validation, SLA capacity guards, policy pricing,
 * warehouse routing, cancellation compensation, and notifications.
 */
public class OrderService {

    private static final double MANUAL_REVIEW_LIMIT = 5000.0;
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
        if (subtotal > MANUAL_REVIEW_LIMIT && order.getCustomerTier() == CustomerTier.STANDARD) {
            notificationDispatcher.dispatch(order, "HOLD_REVIEW", subtotal);
            return "HOLD_MANUAL_REVIEW";
        }
        if (!inventoryService.supportsExpeditedBundle(order)) {
            notificationDispatcher.dispatch(order, "SLA_DEFERRED", subtotal);
            return "DEFERRED_EXPEDITED_CAPACITY";
        }
        String hub = inventoryService.selectWarehouse(order);
        if (!inventoryService.reserveForOrder(order)) {
            notificationDispatcher.dispatch(order, "OUT_OF_STOCK", subtotal);
            return "REJECTED_OUT_OF_STOCK";
        }
        double adjustment = pricingPolicy.isApplicable(order)
                ? pricingPolicy.computeAdjustment(order, subtotal)
                : 0.0;
        double adjusted = Math.max(0.0, subtotal + adjustment);
        double total = adjusted
                + shippingCalculator.calculateFee(order, adjusted)
                + taxCalculator.calculateTax(order, adjusted);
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
