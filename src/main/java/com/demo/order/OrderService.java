package com.demo.order;

/**
 * Coordinates order validation, fraud screening, hold release, SLA guards,
 * policy pricing, warehouse routing, and notifications.
 */
public class OrderService {

    private static final double MANUAL_REVIEW_LIMIT = 5000.0;
    private final InventoryService inventoryService;
    private final OrderPolicy pricingPolicy;
    private final ShippingCalculator shippingCalculator;
    private final RegionalTaxCalculator taxCalculator;
    private final NotificationDispatcher notificationDispatcher;
    private final FraudDetector fraudDetector;

    public OrderService(
            InventoryService inventoryService,
            OrderPolicy pricingPolicy,
            ShippingCalculator shippingCalculator,
            RegionalTaxCalculator taxCalculator,
            NotificationDispatcher notificationDispatcher) {
        this(inventoryService, pricingPolicy, shippingCalculator, taxCalculator,
                notificationDispatcher, new FraudDetector());
    }

    public OrderService(
            InventoryService inventoryService,
            OrderPolicy pricingPolicy,
            ShippingCalculator shippingCalculator,
            RegionalTaxCalculator taxCalculator,
            NotificationDispatcher notificationDispatcher,
            FraudDetector fraudDetector) {
        this.inventoryService = inventoryService;
        this.pricingPolicy = pricingPolicy;
        this.shippingCalculator = shippingCalculator;
        this.taxCalculator = taxCalculator;
        this.notificationDispatcher = notificationDispatcher;
        this.fraudDetector = fraudDetector;
    }

    public String processOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            return "REJECTED_EMPTY";
        }
        double subtotal = order.subtotal();
        if (subtotal <= 0.0) {
            return "REJECTED_INVALID_AMOUNT";
        }
        if (fraudDetector.requiresManualReview(order)
                || (subtotal > MANUAL_REVIEW_LIMIT && order.getCustomerTier() == CustomerTier.STANDARD)) {
            inventoryService.markOrderHeldForReview(order.getOrderId());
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

    public boolean approveHeldOrder(Order order) {
        if (order == null || !inventoryService.clearReviewHold(order.getOrderId())) {
            return false;
        }
        if (!inventoryService.reserveForOrder(order)) {
            return false;
        }
        notificationDispatcher.dispatch(order, "APPROVED_AFTER_REVIEW", order.subtotal());
        return true;
    }

    public boolean cancelOrder(Order order) {
        if (order == null || !inventoryService.releaseReservation(order)) {
            return false;
        }
        notificationDispatcher.dispatch(order, "CANCELLED", 0.0);
        return true;
    }
}
