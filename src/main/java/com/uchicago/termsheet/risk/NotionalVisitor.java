package com.uchicago.termsheet.risk;

import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.OptionLeg;

/**
 * Computes total absolute notional across the tree. A second visitor
 * implementation demonstrates the Visitor pattern's open-closed property:
 * adding this measure required zero changes to the Product hierarchy.
 */
public final class NotionalVisitor implements RiskVisitor {

    private double total = 0.0;

    @Override public void visit(CashflowLeg leg) { total += Math.abs(leg.getNotional()); }
    @Override public void visit(OptionLeg leg)   { total += Math.abs(leg.getNotional()); }

    public double getTotal() { return total; }
}
