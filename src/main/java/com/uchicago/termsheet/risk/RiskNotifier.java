package com.uchicago.termsheet.risk;

import com.uchicago.termsheet.pricing.PricedTrade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer pattern. {@link RiskListener}s register with the notifier and are
 * called when a priced trade exceeds the configured notional threshold.
 */
public final class RiskNotifier {

    private static final Logger log = LoggerFactory.getLogger(RiskNotifier.class);

    public interface RiskListener {
        void onThresholdBreach(PricedTrade trade, double delta);
    }

    private final List<RiskListener> listeners = new CopyOnWriteArrayList<>();
    private final double notionalThreshold;

    public RiskNotifier(double notionalThreshold) {
        this.notionalThreshold = notionalThreshold;
    }

    public void register(RiskListener listener) {
        listeners.add(listener);
    }

    public void evaluate(PricedTrade trade) {
        if (trade.getTrade().getTotalNotional() >= notionalThreshold) {
            DeltaVisitor dv = new DeltaVisitor();
            trade.getTrade().getProduct().accept(dv);
            log.info("threshold breach trade={} delta={}",
                    trade.getTrade().getTradeId(), dv.getDelta());
            for (RiskListener l : listeners) {
                l.onThresholdBreach(trade, dv.getDelta());
            }
        }
    }
}
