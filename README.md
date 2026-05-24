# Term Sheet Processing Pipeline

A heterogeneous document processing pipeline built with Apache Camel and ActiveMQ
Artemis, demonstrating the integration of Gang-of-Four design patterns with EIP
patterns for a final project in MPCS Software Architecture (Spring 2026).

## Build and run

Requires JDK 8, Maven 3.6+, and a standalone ActiveMQ Artemis broker.

This project targets Java 8 with Camel 3.14.10 LTS (the last Camel 3 line
that supports Java 8) and Artemis 2.19.1 (the last Artemis line on
`javax.jms`).

### One-time broker setup

1. Download Artemis 2.19.1
2. Unzip
3. Create a broker instance:

   ```
   cd C:\apache-artemis-2.19.1
   bin\artemis create C:\artemis-broker --user admin --password admin --require-login
   ```

### Each time you want to run the demo

Start the broker in one terminal:

```
cd C:\artemis-broker
bin\artemis run
```

Open the management console at **http://localhost:8161/console** (login `admin / admin`).

In another terminal, build and run the pipeline:

```
mvn -DskipTests package
mvn test                  # runs unit tests covering each pattern
mvn exec:java             # connects to the broker, drops sample files in
```

```bash
mvn -DskipTests package      # ~30s on first run (downloads Camel + Artemis)
mvn test                     # runs unit tests covering each pattern
mvn exec:java                # connects to the standalone broker and runs the pipeline
```

The application connects to a standalone Artemis broker over TCP. With
both running, drop a sample file into one of the watched folders:

```bash
cp sample-input/json/trade-001.json sample-input/json/trade-002.json
```

Watch the log trace through:

```
ingestion -> format detection -> translation -> validation
  -> split into legs -> 4 parallel pricing workers -> aggregation
  -> publish to topic -> fan-out (booking, risk, regulatory)
```

## UML diagrams

See [docs/architecture-uml.md](docs/architecture-uml.md) for Mermaid UML
diagrams covering the class relationships and the end-to-end pipeline flow.

## Pattern map

| Pattern             | Type   | Where it lives                                                          |
|---------------------|--------|-------------------------------------------------------------------------|
| Composite           | GoF    | `canonical/Product`, `MultiLegProduct`, `CashflowLeg`, `OptionLeg`      |
| Builder             | GoF    | `canonical/CanonicalTradeBuilder`                                       |
| Iterator            | GoF    | `canonical/LegFlattener`                                                |
| Strategy            | GoF    | `pricing/PricingStrategy` + `BlackScholesStrategy`, `DiscountedCashflow`|
| Decorator           | GoF    | `pricing/PricingDecorator` + `Caching`, `Metrics`, `Audit`              |
| Abstract Factory    | GoF    | `pricing/PricingEngineFactory`                                          |
| Visitor             | GoF    | `risk/RiskVisitor` + `DeltaVisitor`, `NotionalVisitor`                  |
| Chain of Responsibility | GoF | `validators/ValidatorChain` + concrete validators                      |
| Observer            | GoF    | `risk/RiskNotifier` + `RiskListener`                                    |
| Template Method     | GoF    | `translators/AbstractTradeTranslator`                                   |
| Adapter             | GoF    | `translators/JsonTradeTranslator`, `XmlTradeTranslator` (over Jackson/DOM) |
| Singleton           | GoF    | `config/CounterpartyRegistry`                                           |
| Content-Based Router| EIP    | `app/PipelineRoutes` (translator dispatch via `format` header)          |
| Message Translator  | EIP    | three concrete `*TradeTranslator` classes                               |
| Splitter            | EIP    | `routing/LegSplitterProcessor`                                          |
| Aggregator          | EIP    | `routing/PricedTradeAggregationStrategy` + Camel `aggregate()`          |
| Correlation Identifier | EIP | `tradeId` header on `LegPricingRequest` / `LegPriceResult`              |
| Competing Consumers | EIP    | `?concurrentConsumers=4` on `leg.pricing.queue`                         |
| Message Filter      | EIP    | `.filter(simple("${body.totalNotional} >= 100000"))`                    |
| Invalid Message Channel | EIP | `onException(TranslationException).to("...invalid.format.queue")`     |
| Dead Letter Channel | EIP    | `.to("jms:queue:dead.letter.queue")` on validation failure              |
| Publish-Subscribe Channel | EIP | `jms:topic:priced.trade.topic` with three durable subscribers          |
| Dynamic Router      | EIP    | regulatory route's runtime predicate on notional threshold              |
| Messaging Gateway   | EIP    | `gateway/BookingSystemGateway` interface + `CamelBookingGateway` impl   |

## Layout

```
src/main/java/com/uchicago/termsheet/
├── app/          — Main, RouteBuilder, RiskRegistry
├── canonical/    — Product Composite tree, CanonicalTrade, Builder, Iterator
├── config/       — Singleton registry
├── gateway/      — Messaging Gateway
├── pricing/      — Strategy hierarchy + Decorators + Abstract Factory + DTOs
├── risk/         — Visitor hierarchy + Observer
├── routing/      — Camel processors backing each EIP stage
├── translators/  — Template Method skeleton + 3 concrete translators
└── validators/   — Chain of Responsibility validators
```

## Notes for graders

The Camel `@aggregate(...)` step uses `completionSize(Expression)` taking the
per-trade total leg count as a header — this gives a precise completion
predicate rather than a fixed batch size. The aggregation strategy walks
the partial result list across partial completions; the final Camel step
attaches the original `CanonicalTrade` (stashed at split time) to produce
a `PricedTrade` ready for distribution.

The Decorator stack is applied outermost-first as
`Metrics(Caching(Audit(core)))`, so:
- the metrics layer times the whole call including a cache lookup,
- the cache short-circuits both audit logging and the core computation on hit,
- the audit log only fires on cache miss, recording one entry per real computation.

Order is intentional and documented in `PricingEngineFactory.engineFor`.
