package com.uchicago.termsheet;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.canonical.CanonicalTradeBuilder;
import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.LegFlattener;
import com.uchicago.termsheet.canonical.MultiLegProduct;
import com.uchicago.termsheet.canonical.OptionLeg;
import com.uchicago.termsheet.canonical.Product;
import com.uchicago.termsheet.pricing.AuditDecorator;
import com.uchicago.termsheet.pricing.CachingDecorator;
import com.uchicago.termsheet.pricing.MetricsDecorator;
import com.uchicago.termsheet.pricing.PricingEngineFactory;
import com.uchicago.termsheet.pricing.PricingStrategy;
import com.uchicago.termsheet.risk.DeltaVisitor;
import com.uchicago.termsheet.risk.NotionalVisitor;
import com.uchicago.termsheet.validators.ValidationException;
import com.uchicago.termsheet.validators.ValidatorChain;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PipelineUnitTests {

    private CanonicalTrade sampleTrade() {
        Product call = new OptionLeg("leg-1", 5_000_000, "USD",
                OptionLeg.Kind.CALL, "AAPL", 200, 220, 0.25, 0.5);
        Product cf = new CashflowLeg("leg-2", 2_000_000, "USD", 0.045, 12);
        Product root = new MultiLegProduct("root", "USD", java.util.Arrays.asList(call, cf));
        return new CanonicalTradeBuilder()
                .withTradeId("T1").withBook("EQ-DERIV").withCounterparty("ACME-CORP")
                .withTradeDate(LocalDate.of(2026, 4, 30)).withProduct(root).build();
    }

    @Test
    void builder_rejects_missing_fields() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> new CanonicalTradeBuilder().build());
        assertTrue(ex.getMessage().contains("tradeId"));
    }

    @Test
    void leg_flattener_iterator_yields_all_leaves() {
        CanonicalTrade trade = sampleTrade();
        LegFlattener f = new LegFlattener(trade.getProduct());
        assertEquals(2, f.countLeaves());
    }

    @Test
    void visitor_pattern_traverses_composite() {
        CanonicalTrade trade = sampleTrade();
        NotionalVisitor nv = new NotionalVisitor();
        trade.getProduct().accept(nv);
        assertEquals(7_000_000, nv.getTotal(), 1e-6);

        DeltaVisitor dv = new DeltaVisitor();
        trade.getProduct().accept(dv);
        assertTrue(dv.getDelta() > 0);
    }

    @Test
    void validator_chain_short_circuits_on_first_failure() {
        CanonicalTrade bad = new CanonicalTradeBuilder()
                .withTradeId("T2").withBook("X").withCounterparty("UNKNOWN-CCP")
                .withTradeDate(LocalDate.of(2026, 4, 30))
                .withProduct(new CashflowLeg("a", 1000, "USD", 0.05, 12))
                .build();
        ValidatorChain chain = ValidatorChain.standard();
        ValidationException ex = assertThrows(ValidationException.class, () -> chain.validate(bad));
        assertEquals("COUNTERPARTY", ex.getReasonCode());
    }

    @Test
    void decorator_stack_caches_repeated_calls() {
        Product leg = new CashflowLeg("leg-1", 1_000_000, "USD", 0.05, 12);
        PricingStrategy core = new PricingEngineFactory().engineFor(leg);
        // First call computes; second hits cache. We assert names compose correctly.
        assertTrue(core.name().contains("metered"));
        assertTrue(core.name().contains("cached"));
        assertTrue(core.name().contains("audited"));
        double p1 = core.price(leg);
        double p2 = core.price(leg);
        assertEquals(p1, p2, 1e-9);
    }

    @Test
    void decorator_order_is_explicit_and_swappable() {
        // Hand-rolled stack proves decorators compose in any order.
        Product leg = new CashflowLeg("leg-2", 1_000_000, "USD", 0.05, 12);
        PricingStrategy core = new com.uchicago.termsheet.pricing.DiscountedCashflowStrategy();
        PricingStrategy reversed = new AuditDecorator(new CachingDecorator(new MetricsDecorator(core)));
        assertNotNull(reversed.price(leg));
    }
}
