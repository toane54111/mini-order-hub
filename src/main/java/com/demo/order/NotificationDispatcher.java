package com.demo.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Formats and records outbound order lifecycle and carrier-tier notifications.
 */
public class NotificationDispatcher {

    private final List<String> sentMessages = new ArrayList<>();

    public String dispatch(Order order, String status, double finalAmount) {
        String channel = selectChannel(order);
        String message = formatMessage(order, status, channel, finalAmount);
        sentMessages.add(message);
        return message;
    }

    public String dispatchCarrierNotice(Order order, String carrierTier) {
        String channel = selectChannel(order);
        String message = "[" + channel + "] Order " + order.getOrderId()
                + " assigned carrier=" + carrierTier
                + " destination=" + order.getCountryCode();
        sentMessages.add(message);
        return message;
    }

    public String selectChannel(Order order) {
        if (order.getCustomerTier() == CustomerTier.PLATINUM) {
            return "PRIORITY_SMS";
        }
        if (order.isExpedited()) {
            return "PUSH";
        }
        return "EMAIL";
    }

    public String formatMessage(Order order, String status, String channel, double finalAmount) {
        String prefix = order.isExpedited() ? "[EXPRESS] " : "[STANDARD] ";
        return "[" + channel + "] " + prefix
                + "Order " + order.getOrderId()
                + " (" + order.getCustomerId() + ")"
                + " status=" + status
                + " total=" + String.format("%.2f", finalAmount);
    }

    public List<String> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }
}
