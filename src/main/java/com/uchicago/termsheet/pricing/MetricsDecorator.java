package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MetricsDecorator extends PricingDecorator {

    private static final Logger log = LoggerFactory.getLogger(MetricsDecorator.class);

    public MetricsDecorator(PricingStrategy delegate) { super(delegate); }

    @Override protected String decoratorName() { return "metered"; }

    @Override
    public double price(Product product) {
        long start = System.nanoTime();
        try {
            return delegate.price(product);
        } finally {
            long us = (System.nanoTime() - start) / 1_000;
            log.info("priced leg {} via {} in {} us",
                    product.getLegId(), delegate.name(), us);
        }
    }
}
