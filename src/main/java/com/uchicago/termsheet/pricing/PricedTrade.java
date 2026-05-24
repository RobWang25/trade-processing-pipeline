package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.CanonicalTrade;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public final class PricedTrade implements Serializable {

    private static final long serialVersionUID = 1L;

    private final CanonicalTrade trade;
    private final ArrayList<LegPriceResult> legPrices;
    private final double totalPrice;

    public PricedTrade(CanonicalTrade trade, List<LegPriceResult> legPrices) {
        this.trade = trade;
        this.legPrices = new ArrayList<>(legPrices);
        this.totalPrice = legPrices.stream().mapToDouble(LegPriceResult::getPrice).sum();
    }

    public CanonicalTrade getTrade() { return trade; }
    public List<LegPriceResult> getLegPrices() {
        return java.util.Collections.unmodifiableList(legPrices);
    }
    public double getTotalPrice() { return totalPrice; }
}
