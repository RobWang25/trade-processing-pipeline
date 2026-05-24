package com.uchicago.termsheet.routing;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.pricing.LegPriceResult;
import com.uchicago.termsheet.pricing.PricedTrade;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Exchange;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregator implementation. Camel groups by {@code tradeId} (the Correlation
 * Identifier); this strategy folds each {@link LegPriceResult} into a
 * growing list. The route's completion predicate fires when the list size
 * reaches {@code totalLegs}.
 *
 * <p>The {@link CanonicalTrade} originally split here is restored from a
 * thread-safe map keyed by trade id, populated by the Splitter route.
 */
public final class PricedTradeAggregationStrategy implements AggregationStrategy {

    private final java.util.concurrent.ConcurrentMap<String, CanonicalTrade> trades;

    public PricedTradeAggregationStrategy(
            java.util.concurrent.ConcurrentMap<String, CanonicalTrade> trades) {
        this.trades = trades;
    }

    @Override
    public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
        LegPriceResult incoming = newExchange.getIn().getBody(LegPriceResult.class);

        if (oldExchange == null) {
            List<LegPriceResult> seed = new ArrayList<>();
            seed.add(incoming);
            newExchange.getIn().setBody(seed);
            return newExchange;
        }

        @SuppressWarnings("unchecked")
        List<LegPriceResult> acc = oldExchange.getIn().getBody(List.class);
        acc.add(incoming);
        return oldExchange;
    }

    /** Called by the route after the completion predicate fires. */
    public PricedTrade finalize(String tradeId, List<LegPriceResult> legs) {
        CanonicalTrade trade = trades.remove(tradeId);
        return new PricedTrade(trade, legs);
    }
}
