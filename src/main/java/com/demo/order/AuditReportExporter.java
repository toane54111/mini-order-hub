package com.demo.order;

import java.util.List;

/**
 * Exports concise CSV audit summaries combining pricing and fraud risk evaluations.
 */
public class AuditReportExporter {

    private final PricingService pricingService;
    private final FraudDetector fraudDetector;

    public AuditReportExporter(PricingService pricingService, FraudDetector fraudDetector) {
        this.pricingService = pricingService;
        this.fraudDetector = fraudDetector;
    }

    public String exportCsv(List<Order> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("orderId,customerTier,netTotal,riskScore,verdict\n");
        if (orders == null || orders.isEmpty()) {
            return sb.toString();
        }
        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            double net = pricingService.calculateNetTotal(order);
            int risk = fraudDetector.assessRiskScore(order);
            String verdict = fraudDetector.classifyVerdict(order);
            sb.append(order.getOrderId()).append(',')
                    .append(order.getCustomerTier().name()).append(',')
                    .append(String.format("%.2f", net)).append(',')
                    .append(risk).append(',')
                    .append(verdict).append('\n');
        }
        return sb.toString();
    }

    public long countHighRiskOrders(List<Order> orders) {
        if (orders == null) {
            return 0L;
        }
        long count = 0L;
        for (Order order : orders) {
            if (order != null && fraudDetector.requiresManualReview(order)) {
                count++;
            }
        }
        return count;
    }
}
