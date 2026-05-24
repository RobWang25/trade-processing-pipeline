package com.uchicago.termsheet.canonical;

import com.uchicago.termsheet.risk.RiskVisitor;

import java.io.Serializable;

/**
 * Root of the Composite hierarchy. Every product — leaf or composite —
 * implements this interface so the pipeline can treat single-leg and
 * multi-leg products uniformly.
 *
 * <p>The {@link #accept(RiskVisitor)} method is the Visitor hook: risk
 * measures are added by writing new visitors, not by modifying products.
 *
 * <p>Extends {@link Serializable} because {@link CanonicalTrade} is sent
 * through JMS and contains a Product reference.
 */
public interface Product extends Serializable {

    /** Stable identifier within a trade (e.g. "leg-1"). */
    String getLegId();

    /** Notional in the product's economic currency. */
    double getNotional();

    /** ISO currency code, e.g. "USD". */
    String getCurrency();

    /** Visitor double-dispatch hook. */
    void accept(RiskVisitor visitor);
}
