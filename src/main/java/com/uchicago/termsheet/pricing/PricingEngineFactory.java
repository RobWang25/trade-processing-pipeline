package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.OptionLeg;
import com.uchicago.termsheet.canonical.Product;

/**
 * Abstract Factory: returns a fully wired {@link PricingStrategy} (concrete
 * strategy + decorator stack) appropriate for the given product type.
 *
 * <p>Decorator stack order, outermost first: metrics -> caching -> audit -> core.
 * Outermost runs first — so metrics times the whole thing including cache lookup,
 * caching short-circuits the audit + core, and audit logs only on cache miss.
 */
public final class PricingEngineFactory {

    /** Returns a decorated strategy ready to price the given product. */
    public PricingStrategy engineFor(Product product) {
        PricingStrategy core = coreStrategyFor(product);
        return new MetricsDecorator(
                new CachingDecorator(
                        new AuditDecorator(core)));
    }

    private PricingStrategy coreStrategyFor(Product product) {
        if (product instanceof OptionLeg) {
            return new BlackScholesStrategy();
        }
        if (product instanceof CashflowLeg) {
            return new DiscountedCashflowStrategy();
        }
        throw new IllegalArgumentException(
                "no pricing engine for " + product.getClass().getSimpleName());
    }
}
