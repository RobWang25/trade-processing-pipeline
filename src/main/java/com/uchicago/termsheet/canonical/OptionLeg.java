package com.uchicago.termsheet.canonical;

import com.uchicago.termsheet.risk.RiskVisitor;

/**
 * Leaf in the Composite hierarchy. An option leg with strike and underlying.
 */
public final class OptionLeg implements Product {

    private static final long serialVersionUID = 1L;

    public enum Kind { CALL, PUT }

    private final String legId;
    private final double notional;
    private final String currency;
    private final Kind kind;
    private final String underlying;
    private final double strike;
    private final double spot;
    private final double volatility;
    private final double timeToExpiryYears;

    public OptionLeg(String legId, double notional, String currency, Kind kind,
                     String underlying, double strike, double spot,
                     double volatility, double timeToExpiryYears) {
        this.legId = legId;
        this.notional = notional;
        this.currency = currency;
        this.kind = kind;
        this.underlying = underlying;
        this.strike = strike;
        this.spot = spot;
        this.volatility = volatility;
        this.timeToExpiryYears = timeToExpiryYears;
    }

    public Kind getKind() { return kind; }
    public String getUnderlying() { return underlying; }
    public double getStrike() { return strike; }
    public double getSpot() { return spot; }
    public double getVolatility() { return volatility; }
    public double getTimeToExpiryYears() { return timeToExpiryYears; }

    @Override public String getLegId() { return legId; }
    @Override public double getNotional() { return notional; }
    @Override public String getCurrency() { return currency; }

    @Override public void accept(RiskVisitor visitor) {
        visitor.visit(this);
    }
}
