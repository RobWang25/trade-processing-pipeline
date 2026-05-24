package com.uchicago.termsheet.pricing;

import java.io.Serializable;

public final class LegPriceResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String tradeId;
    private final String legId;
    private final double price;
    private final String strategy;

    public LegPriceResult(String tradeId, String legId, double price, String strategy) {
        this.tradeId = tradeId;
        this.legId = legId;
        this.price = price;
        this.strategy = strategy;
    }

    public String getTradeId() { return tradeId; }
    public String getLegId() { return legId; }
    public double getPrice() { return price; }
    public String getStrategy() { return strategy; }
}
