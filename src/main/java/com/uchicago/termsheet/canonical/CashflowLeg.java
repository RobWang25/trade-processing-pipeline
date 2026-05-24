package com.uchicago.termsheet.canonical;

import com.uchicago.termsheet.risk.RiskVisitor;

/**
 * Leaf in the Composite hierarchy. A simple fixed or floating cashflow stream.
 */
public final class CashflowLeg implements Product {

    private static final long serialVersionUID = 1L;

    private final String legId;
    private final double notional;
    private final String currency;
    private final double rate;          // annualized rate
    private final int paymentMonths;    // tenor in months

    public CashflowLeg(String legId, double notional, String currency,
                       double rate, int paymentMonths) {
        this.legId = legId;
        this.notional = notional;
        this.currency = currency;
        this.rate = rate;
        this.paymentMonths = paymentMonths;
    }

    public double getRate() { return rate; }
    public int getPaymentMonths() { return paymentMonths; }

    @Override public String getLegId() { return legId; }
    @Override public double getNotional() { return notional; }
    @Override public String getCurrency() { return currency; }

    @Override public void accept(RiskVisitor visitor) {
        visitor.visit(this);
    }
}
