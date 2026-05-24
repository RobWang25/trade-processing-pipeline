package com.uchicago.termsheet.risk;

import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.MultiLegProduct;
import com.uchicago.termsheet.canonical.OptionLeg;

/**
 * Visitor over the Product Composite. Each concrete visitor computes one
 * derived measure (delta, vega, total notional, ...). Adding a new measure
 * means writing a new visitor — the Product classes never change.
 *
 * <p>Default methods give every visitor a no-op implementation for nodes
 * it doesn't care about, so concrete visitors only override what they need.
 */
public interface RiskVisitor {

    default void visit(CashflowLeg leg) { }
    default void visit(OptionLeg leg) { }
    default void visit(MultiLegProduct composite) { }
}
