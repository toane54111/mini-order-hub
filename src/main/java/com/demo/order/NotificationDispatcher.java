package com.demo.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Records outbound order status notifications for downstream delivery.
 */
public class NotificationDispatcher {

    private final List<String> sentMessages = new ArrayList<>();

    public String dispatch(Order order, String status, double finalAmount) {
        String message = formatMessage(order, status, finalAmount);
        sentMessages.add(message);
        return message;
    }

    public String formatMessage(Order order, String status, double finalAmount) {
        String prefix = order.isExpedited() ? "[EXPRESS] " : "[STANDARD] ";
        return prefix + "Order " + order.getOrderId()
                + " for " + order.getCustomerId()
                + " -> " + status
                + " (total=" + String.format("%.2f", finalAmount) + ")";
    }

    public List<String> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }
}
