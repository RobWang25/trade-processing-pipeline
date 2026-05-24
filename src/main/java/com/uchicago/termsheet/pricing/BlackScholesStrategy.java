package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.OptionLeg;
import com.uchicago.termsheet.canonical.Product;

/**
 * Closed-form Black-Scholes for European options. Concrete Strategy.
 */
public final class BlackScholesStrategy implements PricingStrategy {

    private static final double RISK_FREE_RATE = 0.04;

    @Override public String name() { return "black-scholes"; }

    @Override
    public double price(Product product) {
        if (!(product instanceof OptionLeg)) {
            throw new IllegalArgumentException(
                    "BlackScholes only prices OptionLeg, got " + product.getClass());
        }
        OptionLeg opt = (OptionLeg) product;
        double s = opt.getSpot();
        double k = opt.getStrike();
        double sigma = opt.getVolatility();
        double t = opt.getTimeToExpiryYears();
        double r = RISK_FREE_RATE;

        double d1 = (Math.log(s / k) + (r + 0.5 * sigma * sigma) * t)
                / (sigma * Math.sqrt(t));
        double d2 = d1 - sigma * Math.sqrt(t);

        double price;
        switch (opt.getKind()) {
            case CALL:
                price = s * cdf(d1) - k * Math.exp(-r * t) * cdf(d2);
                break;
            case PUT:
                price = k * Math.exp(-r * t) * cdf(-d2) - s * cdf(-d1);
                break;
            default:
                throw new IllegalStateException("unknown kind: " + opt.getKind());
        }
        // Scale by notional (price-per-unit × notional).
        return price * opt.getNotional() / opt.getSpot();
    }

    /** Approximation of the standard normal CDF (Abramowitz & Stegun 26.2.17). */
    private static double cdf(double x) {
        double a1 = 0.319381530, a2 = -0.356563782, a3 = 1.781477937;
        double a4 = -1.821255978, a5 = 1.330274429;
        double k = 1.0 / (1.0 + 0.2316419 * Math.abs(x));
        double w = 1.0 - 1.0 / Math.sqrt(2 * Math.PI)
                * Math.exp(-x * x / 2.0)
                * (a1 * k + a2 * k * k + a3 * Math.pow(k, 3)
                + a4 * Math.pow(k, 4) + a5 * Math.pow(k, 5));
        return x < 0 ? 1.0 - w : w;
    }
}
