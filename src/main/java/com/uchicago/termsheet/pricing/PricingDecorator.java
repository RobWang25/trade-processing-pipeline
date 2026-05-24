package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;

/**
 * Decorator base class. Holds a reference to the wrapped strategy and
 * delegates by default. Concrete decorators override {@link #price(Product)}
 * to add behavior before, after, or instead of the wrapped call.
 *
 * <p>Decorators implement {@link PricingStrategy} themselves so they can be
 * stacked freely:
 * {@code new MetricsDecorator(new CachingDecorator(new AuditDecorator(strategy)))}
 */
public abstract class PricingDecorator implements PricingStrategy {

    protected final PricingStrategy delegate;

    protected PricingDecorator(PricingStrategy delegate) {
        this.delegate = delegate;
    }

    @Override
    public String name() {
        return decoratorName() + "(" + delegate.name() + ")";
    }

    /** Subclasses provide their own short name; appears in {@link #name()}. */
    protected abstract String decoratorName();
}
