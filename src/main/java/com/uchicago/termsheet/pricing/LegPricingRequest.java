package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;

import java.io.Serializable;

/**
 * One unit of work emitted by the Splitter. Carries the parent trade id as
 * a Correlation Identifier so the Aggregator can stitch results back together.
 */
public final class LegPricingRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String tradeId;
    private final int totalLegs;
    private final Product leg;

    public LegPricingRequest(String tradeId, int totalLegs, Product leg) {
        this.tradeId = tradeId;
        this.totalLegs = totalLegs;
        this.leg = leg;
    }

    public String getTradeId() { return tradeId; }
    public int getTotalLegs() { return totalLegs; }
    public Product getLeg() { return leg; }
}
