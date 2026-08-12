package com.demo.order;

/**
 * Coordinates order intake, inventory reservation, pricing, and notifications.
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
        if (!inventoryService.reserveForOrder(order)) {
            return "REJECTED_OUT_OF_STOCK";
        }
        double subtotal = order.subtotal();
        double adjusted = subtotal + pricingPolicy.computeAdjustment(order, subtotal);
        double total = adjusted
                + shippingCalculator.calculateFee(order, adjusted)
                + taxCalculator.calculateTax(order, adjusted);
        notificationDispatcher.dispatch(order, "CONFIRMED", total);
        return "CONFIRMED";
    }
}
