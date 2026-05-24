package com.uchicago.termsheet.app;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.pricing.LegPriceResult;
import com.uchicago.termsheet.pricing.LegPricingRequest;
import com.uchicago.termsheet.pricing.PricedTrade;
import com.uchicago.termsheet.routing.LegSplitterProcessor;
import com.uchicago.termsheet.routing.PricedTradeAggregationStrategy;
import com.uchicago.termsheet.routing.PricingProcessor;
import com.uchicago.termsheet.routing.TranslatorProcessor;
import com.uchicago.termsheet.routing.ValidationProcessor;
import org.apache.camel.builder.RouteBuilder;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Master Camel RouteBuilder. Each route corresponds to a stage in the
 * proposal's pipeline diagram, and each {@code .filter() / .choice() /
 * .split() / .aggregate()} call corresponds to a labeled EIP in the diagram.
 */
public final class PipelineRoutes extends RouteBuilder {

    /** Trade tracking map shared with the Aggregator so it can attach the original trade. */
    private final ConcurrentMap<String, CanonicalTrade> inFlightTrades = new ConcurrentHashMap<>();
    private final PricedTradeAggregationStrategy aggregationStrategy =
            new PricedTradeAggregationStrategy(inFlightTrades);

    /** Notional below which trades are dropped (Message Filter). */
    private static final double NOTIONAL_FLOOR = 100_000.0;

    @Override
    public void configure() {

        // ── Stage 1 + 2: Ingestion -> Normalization ───────────────────────────
        // File consumers tag messages with a format header and drop them onto
        // a single queue. A Content-Based Router dispatches by header to the
        // right Message Translator. Translation failures land on the
        // Invalid Message Channel.
        onException(com.uchicago.termsheet.translators.TranslationException.class)
                .handled(true)
                .log("invalid format on ${header.CamelFileName}: ${exception.message}")
                .to("jms:queue:invalid.format.queue");

        from("file:sample-input/xml?noop=true&include=.*\\.xml")
                .setHeader("format", constant("xml"))
                .to("jms:queue:format.detected.queue");

        from("file:sample-input/json?noop=true&include=.*\\.json")
                .setHeader("format", constant("json"))
                .to("jms:queue:format.detected.queue");

        from("file:sample-input/csv?noop=true&include=.*\\.csv")
                .setHeader("format", constant("csv"))
                .to("jms:queue:format.detected.queue");

        from("jms:queue:format.detected.queue")
                .routeId("normalization")
                .process(new TranslatorProcessor())
                .to("jms:queue:canonical.trade.queue");

        // ── Stage 3: Validation ──────────────────────────────────────────────
        // Chain of Responsibility runs inside ValidationProcessor; the route
        // then uses Camel's choice() to fork on the result. Sub-threshold
        // notionals are dropped via a Message Filter.
        from("jms:queue:canonical.trade.queue")
                .routeId("validation")
                .process(new ValidationProcessor())
                .filter(simple("${body.totalNotional} >= " + NOTIONAL_FLOOR))
                    .choice()
                        .when(header("validationStatus").isEqualTo("PASS"))
                            .to("jms:queue:validated.trade.queue")
                        .otherwise()
                            .log("validation failed ${header.validationReason}: "
                                    + "${header.validationMessage}")
                            .to("jms:queue:dead.letter.queue");

        // ── Stage 4: Enrichment & Pricing ────────────────────────────────────
        // Splitter decomposes multi-leg products into LegPricingRequests.
        // Each request carries the parent trade id (Correlation Identifier).
        from("jms:queue:validated.trade.queue")
                .routeId("split")
                .process(exchange -> {
                    CanonicalTrade t = exchange.getIn().getBody(CanonicalTrade.class);
                    inFlightTrades.put(t.getTradeId(), t);
                })
                .process(new LegSplitterProcessor())
                .split(body())
                    .to("jms:queue:leg.pricing.queue");

        // Competing Consumers: multiple JMS consumers pull in parallel.
        // concurrentConsumers=4 — four threads share the queue.
        from("jms:queue:leg.pricing.queue?concurrentConsumers=4")
                .routeId("price")
                .process(new PricingProcessor())
                .to("jms:queue:leg.priced.queue");

        // Aggregator: groups by tradeId (Correlation Identifier), completes
        // when all legs arrive or the timeout fires.
        from("jms:queue:leg.priced.queue")
                .routeId("aggregate")
                .aggregate(header("tradeId"), aggregationStrategy)
                    .completionSize(header("totalLegs"))
                    .completionTimeout(5_000)
                .process(exchange -> {
                    String tradeId = exchange.getIn().getHeader("tradeId", String.class);
                    @SuppressWarnings("unchecked")
                    List<LegPriceResult> legs = exchange.getIn().getBody(List.class);
                    PricedTrade priced = aggregationStrategy.finalize(tradeId, legs);
                    exchange.getIn().setBody(priced);
                    exchange.getIn().setHeader("tradeId", tradeId);
                    exchange.getIn().setHeader("totalNotional",
                            priced.getTrade().getTotalNotional());
                })
                .to("jms:topic:priced.trade.topic");

        // ── Stage 5 + 6: Risk -> Distribution ─────────────────────────────────
        // Publish-Subscribe topic fans out to multiple consumers. A Dynamic
        // Router decides whether each priced trade gets a copy on regulatory
        // reporting based on a runtime predicate.
        from("jms:topic:priced.trade.topic?clientId=booking&durableSubscriptionName=booking")
                .routeId("booking")
                .log("BOOKING received ${body.trade.tradeId} totalPrice=${body.totalPrice}");

        from("jms:topic:priced.trade.topic?clientId=risk&durableSubscriptionName=risk")
                .routeId("risk")
                .log("RISK received ${body.trade.tradeId}")
                .bean(com.uchicago.termsheet.app.RiskRegistry.class, "evaluate");

        // Dynamic Router: only forward trades over a regulatory threshold.
        from("jms:topic:priced.trade.topic?clientId=reg&durableSubscriptionName=reg")
                .routeId("regulatory")
                .filter(simple("${header.totalNotional} >= 1000000"))
                    .log("REG forwarded ${body.trade.tradeId}")
                    .to("jms:queue:regulatory.queue");
    }
}
