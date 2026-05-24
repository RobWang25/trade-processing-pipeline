package com.uchicago.termsheet.routing;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.validators.ValidationException;
import com.uchicago.termsheet.validators.ValidatorChain;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

/**
 * Camel processor that drives the validator Chain of Responsibility.
 * On failure, sets headers carrying the reason code and message so the
 * route can route to the Dead Letter Channel.
 */
public final class ValidationProcessor implements Processor {

    private final ValidatorChain chain = ValidatorChain.standard();

    @Override
    public void process(Exchange exchange) throws Exception {
        CanonicalTrade trade = exchange.getIn().getBody(CanonicalTrade.class);
        try {
            chain.validate(trade);
            exchange.getIn().setHeader("validationStatus", "PASS");
        } catch (ValidationException ve) {
            exchange.getIn().setHeader("validationStatus", "FAIL");
            exchange.getIn().setHeader("validationReason", ve.getReasonCode());
            exchange.getIn().setHeader("validationMessage", ve.getMessage());
        }
    }
}
