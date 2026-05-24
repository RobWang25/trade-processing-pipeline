package com.uchicago.termsheet.app;

import com.uchicago.termsheet.pricing.PricedTrade;
import com.uchicago.termsheet.risk.RiskNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bean wired into the risk route. Holds a single {@link RiskNotifier} and
 * a sample listener so the Observer pattern is exercised end-to-end.
 */
public final class RiskRegistry {

    private static final Logger log = LoggerFactory.getLogger(RiskRegistry.class);
    private static final RiskNotifier NOTIFIER = new RiskNotifier(500_000.0);

    static {
        NOTIFIER.register((trade, delta) ->
                log.warn("RiskAlert: trade {} breached threshold, delta={}",
                        trade.getTrade().getTradeId(), delta));
    }

    /** Called by Camel's bean DSL: {@code .bean(RiskRegistry.class, "evaluate")}. */
    public static void evaluate(PricedTrade trade) {
        NOTIFIER.evaluate(trade);
    }
}
