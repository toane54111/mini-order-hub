package com.demo.order;

/**
 * Contract for order pricing and adjustment policies.
 * Declares only abstract signatures without method bodies.
 */
public interface OrderPolicy {

    String policyName();

    boolean isApplicable(Order order);

    double computeAdjustment(Order order, double baseAmount);
}
