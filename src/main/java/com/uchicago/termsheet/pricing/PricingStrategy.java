package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;

/**
 * Strategy interface. Each concrete strategy implements one pricing model.
 * Strategies are stateless and reusable; selection happens at runtime via
 * {@link PricingEngineFactory}.
 */
public interface PricingStrategy {
    /** Name used for logging and metrics. */
    String name();

    /** Compute a price for the given product. */
    double price(Product product);
}
