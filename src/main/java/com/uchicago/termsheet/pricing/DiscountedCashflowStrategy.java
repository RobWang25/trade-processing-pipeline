package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.Product;

/**
 * Simple discounted-cashflow pricer for fixed-rate cashflow legs.
 * A second concrete Strategy lets {@link PricingEngineFactory} demonstrate
 * runtime selection.
 */
public final class DiscountedCashflowStrategy implements PricingStrategy {

    private static final double DISCOUNT_RATE = 0.04;

    @Override public String name() { return "discounted-cashflow"; }

    @Override
    public double price(Product product) {
        if (!(product instanceof CashflowLeg)) {
            throw new IllegalArgumentException(
                    "DCF only prices CashflowLeg, got " + product.getClass());
        }
        CashflowLeg leg = (CashflowLeg) product;
        double years = leg.getPaymentMonths() / 12.0;
        double cashflow = leg.getNotional() * leg.getRate() * years;
        return cashflow / Math.pow(1.0 + DISCOUNT_RATE, years);
    }
}
