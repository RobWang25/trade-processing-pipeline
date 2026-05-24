package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuditDecorator extends PricingDecorator {

    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    public AuditDecorator(PricingStrategy delegate) { super(delegate); }

    @Override protected String decoratorName() { return "audited"; }

    @Override
    public double price(Product product) {
        double result = delegate.price(product);
        log.info("AUDIT leg={} strategy={} notional={} price={}",
                product.getLegId(), delegate.name(), product.getNotional(), result);
        return result;
    }
}
