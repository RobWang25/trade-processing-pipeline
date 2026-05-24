package com.uchicago.termsheet.routing;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.canonical.LegFlattener;
import com.uchicago.termsheet.canonical.Product;
import com.uchicago.termsheet.pricing.LegPricingRequest;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import java.util.ArrayList;
import java.util.List;

/**
 * Splitter implementation. Walks the Composite tree via {@link LegFlattener}
 * and produces a list of {@link LegPricingRequest}s, each tagged with the
 * parent trade id (Correlation Identifier) and the total leg count (used by
 * the Aggregator's completion predicate).
 */
public final class LegSplitterProcessor implements Processor {

    @Override
    public void process(Exchange exchange) throws Exception {
        CanonicalTrade trade = exchange.getIn().getBody(CanonicalTrade.class);
        LegFlattener flattener = new LegFlattener(trade.getProduct());
        int total = flattener.countLeaves();

        List<LegPricingRequest> requests = new ArrayList<>(total);
        for (Product leaf : flattener) {
            requests.add(new LegPricingRequest(trade.getTradeId(), total, leaf));
        }

        // Stash the original trade so the Aggregator can attach it to the result.
        exchange.setProperty("originalTrade", trade);
        exchange.getIn().setBody(requests);
    }
}
