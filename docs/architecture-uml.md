# Term Sheet Pipeline UML

This class diagram summarizes the main domain model, routing processors, and
design-pattern relationships in the term sheet processing pipeline.

```mermaid
classDiagram
    direction LR

    namespace app {
        class Main
        class PipelineRoutes
        class RiskRegistry
    }

    namespace canonical {
        class Product {
            <<interface>>
            +getLegId() String
            +getNotional() double
            +getCurrency() String
            +accept(RiskVisitor) void
        }
        class CashflowLeg {
            -legId String
            -notional double
            -currency String
            -rate double
            -paymentMonths int
        }
        class OptionLeg {
            -legId String
            -notional double
            -currency String
            -kind Kind
            -underlying String
            -strike double
            -spot double
            -volatility double
            -timeToExpiryYears double
        }
        class MultiLegProduct {
            -legId String
            -currency String
            -children ArrayList~Product~
            +getChildren() List~Product~
        }
        class CanonicalTrade {
            -tradeId String
            -book String
            -counterparty String
            -tradeDate LocalDate
            -product Product
            +getTotalNotional() double
        }
        class CanonicalTradeBuilder {
            +withTradeId(String) CanonicalTradeBuilder
            +withBook(String) CanonicalTradeBuilder
            +withCounterparty(String) CanonicalTradeBuilder
            +withTradeDate(LocalDate) CanonicalTradeBuilder
            +withProduct(Product) CanonicalTradeBuilder
            +build() CanonicalTrade
        }
        class LegFlattener {
            -root Product
            +iterator() Iterator~Product~
            +countLeaves() int
        }
    }

    namespace translators {
        class AbstractTradeTranslator {
            <<abstract>>
            +translate(String) CanonicalTrade
            #parse(String) RAW
            #toCanonical(RAW) CanonicalTrade
            #validateStructure(RAW) void
        }
        class CsvTradeTranslator
        class JsonTradeTranslator
        class XmlTradeTranslator
        class TranslationException
    }

    namespace validators {
        class Validator {
            <<interface>>
            +validate(CanonicalTrade) void
        }
        class ValidatorChain {
            -chain List~Validator~
            +standard() ValidatorChain
            +validate(CanonicalTrade) void
        }
        class SchemaValidator
        class DateConsistencyValidator
        class CounterpartyValidator
        class ValidationException
    }

    namespace pricing {
        class PricingStrategy {
            <<interface>>
            +name() String
            +price(Product) double
        }
        class PricingDecorator {
            <<abstract>>
            #delegate PricingStrategy
            +name() String
            #decoratorName() String
        }
        class AuditDecorator
        class CachingDecorator
        class MetricsDecorator
        class BlackScholesStrategy
        class DiscountedCashflowStrategy
        class PricingEngineFactory {
            +engineFor(Product) PricingStrategy
        }
        class LegPricingRequest {
            -tradeId String
            -totalLegs int
            -leg Product
        }
        class LegPriceResult {
            -tradeId String
            -legId String
            -price double
            -strategy String
        }
        class PricedTrade {
            -trade CanonicalTrade
            -legPrices ArrayList~LegPriceResult~
            -totalPrice double
        }
    }

    namespace risk {
        class RiskVisitor {
            <<interface>>
            +visit(CashflowLeg) void
            +visit(OptionLeg) void
            +visit(MultiLegProduct) void
        }
        class DeltaVisitor
        class NotionalVisitor
        class RiskNotifier {
            -listeners List~RiskListener~
            -notionalThreshold double
            +register(RiskListener) void
            +evaluate(PricedTrade) void
        }
        class RiskListener {
            <<interface>>
            +onThresholdBreach(PricedTrade, double) void
        }
    }

    namespace routing {
        class TranslatorProcessor
        class ValidationProcessor
        class LegSplitterProcessor
        class PricingProcessor
        class PricedTradeAggregationStrategy {
            -trades ConcurrentMap~String,CanonicalTrade~
            +aggregate(Exchange, Exchange) Exchange
            +finalize(String, List~LegPriceResult~) PricedTrade
        }
    }

    namespace gateway {
        class BookingSystemGateway {
            <<interface>>
            +send(PricedTrade) void
        }
        class CamelBookingGateway {
            -template ProducerTemplate
            -endpoint String
            +send(PricedTrade) void
        }
    }

    class Processor {
        <<Apache Camel>>
    }
    class AggregationStrategy {
        <<Apache Camel>>
    }
    class RouteBuilder {
        <<Apache Camel>>
    }
    class CounterpartyRegistry {
        <<singleton>>
        +getInstance() CounterpartyRegistry
        +isApproved(String) boolean
        +add(String) void
    }

    Product <|.. CashflowLeg
    Product <|.. OptionLeg
    Product <|.. MultiLegProduct
    MultiLegProduct "1" o-- "0..*" Product : children
    CanonicalTrade "1" *-- "1" Product : product
    CanonicalTradeBuilder ..> CanonicalTrade : builds
    CanonicalTradeBuilder ..> Product
    LegFlattener ..> Product : iterates leaves

    AbstractTradeTranslator <|-- CsvTradeTranslator
    AbstractTradeTranslator <|-- JsonTradeTranslator
    AbstractTradeTranslator <|-- XmlTradeTranslator
    AbstractTradeTranslator ..> CanonicalTrade : produces
    CsvTradeTranslator ..> CanonicalTradeBuilder
    JsonTradeTranslator ..> CanonicalTradeBuilder
    XmlTradeTranslator ..> CanonicalTradeBuilder

    Validator <|.. ValidatorChain
    Validator <|.. SchemaValidator
    Validator <|.. DateConsistencyValidator
    Validator <|.. CounterpartyValidator
    ValidatorChain "1" o-- "1..*" Validator : chain
    CounterpartyValidator ..> CounterpartyRegistry

    PricingStrategy <|.. BlackScholesStrategy
    PricingStrategy <|.. DiscountedCashflowStrategy
    PricingStrategy <|.. PricingDecorator
    PricingDecorator <|-- AuditDecorator
    PricingDecorator <|-- CachingDecorator
    PricingDecorator <|-- MetricsDecorator
    PricingDecorator "1" o-- "1" PricingStrategy : delegate
    PricingEngineFactory ..> PricingStrategy : creates
    PricingEngineFactory ..> Product : selects by type
    LegPricingRequest "1" *-- "1" Product : leg
    PricedTrade "1" *-- "1" CanonicalTrade : trade
    PricedTrade "1" *-- "1..*" LegPriceResult : legPrices

    RiskVisitor <|.. DeltaVisitor
    RiskVisitor <|.. NotionalVisitor
    Product ..> RiskVisitor : accept
    RiskNotifier "1" o-- "0..*" RiskListener : listeners
    RiskNotifier ..> DeltaVisitor
    RiskNotifier ..> PricedTrade
    RiskRegistry ..> RiskNotifier

    Processor <|.. TranslatorProcessor
    Processor <|.. ValidationProcessor
    Processor <|.. LegSplitterProcessor
    Processor <|.. PricingProcessor
    AggregationStrategy <|.. PricedTradeAggregationStrategy
    RouteBuilder <|-- PipelineRoutes
    PipelineRoutes *-- PricedTradeAggregationStrategy
    PipelineRoutes ..> TranslatorProcessor
    PipelineRoutes ..> ValidationProcessor
    PipelineRoutes ..> LegSplitterProcessor
    PipelineRoutes ..> PricingProcessor

    TranslatorProcessor "1" o-- "3" AbstractTradeTranslator : format map
    ValidationProcessor "1" o-- "1" ValidatorChain
    LegSplitterProcessor ..> LegFlattener
    LegSplitterProcessor ..> LegPricingRequest
    PricingProcessor "1" o-- "1" PricingEngineFactory
    PricingProcessor ..> LegPricingRequest
    PricingProcessor ..> LegPriceResult
    PricedTradeAggregationStrategy ..> PricedTrade

    BookingSystemGateway <|.. CamelBookingGateway
    CamelBookingGateway ..> PricedTrade
```

## Pipeline Flow

```mermaid
flowchart LR
    xml[XML files] --> detected[format.detected.queue]
    json[JSON files] --> detected
    csv[CSV files] --> detected
    detected --> translator[TranslatorProcessor]
    translator --> canonical[canonical.trade.queue]
    translator -. TranslationException .-> invalid[invalid.format.queue]
    canonical --> validator[ValidationProcessor]
    validator --> filter{notional >= 100000}
    filter -- no --> dropped[dropped]
    filter -- yes --> pass{validationStatus}
    pass -- FAIL --> dlq[dead.letter.queue]
    pass -- PASS --> validated[validated.trade.queue]
    validated --> splitter[LegSplitterProcessor]
    splitter --> legQueue[leg.pricing.queue]
    legQueue --> pricing[PricingProcessor x4]
    pricing --> pricedLegs[leg.priced.queue]
    pricedLegs --> aggregate[PricedTradeAggregationStrategy]
    aggregate --> topic[priced.trade.topic]
    topic --> booking[booking durable subscriber]
    topic --> risk[RiskRegistry / RiskNotifier]
    topic --> regulatory{notional >= 1000000}
    regulatory -- yes --> regQueue[regulatory.queue]
```
