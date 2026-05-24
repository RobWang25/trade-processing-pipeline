package com.uchicago.termsheet.risk;

import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.OptionLeg;

/**
 * Computes a simple delta exposure across the tree.
 * Cashflow legs contribute their notional (delta-1 instrument).
 * Option legs contribute a Black-Scholes-ish approximate delta times notional.
 */
public final class DeltaVisitor implements RiskVisitor {

    private double delta = 0.0;

    @Override
    public void visit(CashflowLeg leg) {
        delta += leg.getNotional();
    }

    @Override
    public void visit(OptionLeg leg) {
        // Approximation: in-the-money calls have delta near 1, OTM near 0;
        // puts have negative delta. Detail isn't the point — Visitor structure is.
        double moneyness = leg.getSpot() / leg.getStrike();
        double approx;
        switch (leg.getKind()) {
            case CALL:
                approx = Math.min(1.0, Math.max(0.0, moneyness - 0.5));
                break;
            case PUT:
                approx = -Math.min(1.0, Math.max(0.0, 1.5 - moneyness));
                break;
            default:
                throw new IllegalStateException("unknown kind: " + leg.getKind());
        }
        delta += approx * leg.getNotional();
    }

    public double getDelta() { return delta; }
}
