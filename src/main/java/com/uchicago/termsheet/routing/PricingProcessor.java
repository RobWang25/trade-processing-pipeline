package com.uchicago.termsheet.routing;

import com.uchicago.termsheet.pricing.LegPriceResult;
import com.uchicago.termsheet.pricing.LegPricingRequest;
import com.uchicago.termsheet.pricing.PricingEngineFactory;
import com.uchicago.termsheet.pricing.PricingStrategy;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/**
 * Camel processor backing the Competing Consumers stage. Pulls a single
 * {@link LegPricingRequest} from the leg pricing queue, asks the Abstract
 * Factory for a wired strategy, prices the leg, and emits a
 * {@link LegPriceResult}.
 */
public final class PricingProcessor implements Processor {

    private final PricingEngineFactory factory = new PricingEngineFactory();

    @Override
    public void process(Exchange exchange) throws Exception {
        LegPricingRequest req = exchange.getIn().getBody(LegPricingRequest.class);
        PricingStrategy engine = factory.engineFor(req.getLeg());
        double price = engine.price(req.getLeg());

        exchange.getIn().setBody(new LegPriceResult(
                req.getTradeId(),
                req.getLeg().getLegId(),
                price,
                engine.name()));
        exchange.getIn().setHeader("tradeId", req.getTradeId());
        exchange.getIn().setHeader("totalLegs", req.getTotalLegs());
    }
}
