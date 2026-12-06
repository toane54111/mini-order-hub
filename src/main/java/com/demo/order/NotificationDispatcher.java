package com.demo.order;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Formats and records outbound order, carrier-tier, peak-season, and insured delivery notices.
 */
public class NotificationDispatcher {

    private static final double INSURED_NOTICE_THRESHOLD = 800.0;
    private final List<String> sentMessages = new ArrayList<>();
    private boolean peakSeasonBannerEnabled;

    public void setPeakSeasonBannerEnabled(boolean enabled) {
        this.peakSeasonBannerEnabled = enabled;
    }

    public String dispatch(Order order, String status, double finalAmount) {
        String channel = selectChannel(order);
        String message = formatMessage(order, status, channel, finalAmount);
        sentMessages.add(message);
        return message;
    }

    public String dispatchCarrierNotice(Order order, String carrierTier) {
        String channel = selectChannel(order);
        String suffix = peakSeasonBannerEnabled ? " [PEAK_SLA_NOTICE]" : "";
        String insuredTag = order.subtotal() >= INSURED_NOTICE_THRESHOLD ? " [INSURED_PARCEL]" : "";
        String message = "[" + channel + "] Order " + order.getOrderId()
                + " assigned carrier=" + carrierTier
                + " destination=" + order.getCountryCode() + suffix + insuredTag;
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
        String peakTag = peakSeasonBannerEnabled ? " (Peak delivery window)" : "";
        String insuredTag = finalAmount >= INSURED_NOTICE_THRESHOLD ? " [Insured]" : "";
        return "[" + channel + "] " + prefix
                + "Order " + order.getOrderId()
                + " (" + order.getCustomerId() + ")"
                + " status=" + status
                + " total=" + String.format("%.2f", finalAmount) + peakTag + insuredTag;
    }

    public List<String> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }
}
