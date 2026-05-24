package com.uchicago.termsheet.validators;

import com.uchicago.termsheet.canonical.CanonicalTrade;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Chain of Responsibility composition. Each validator runs in order; the
 * first failure short-circuits and the rest are skipped. Order matters —
 * cheap structural checks run before expensive lookups.
 */
public final class ValidatorChain implements Validator {

    private final List<Validator> chain;

    public ValidatorChain(List<Validator> chain) {
        this.chain = Collections.unmodifiableList(new ArrayList<>(chain));
    }

    /** Default chain wiring used by the Camel route. */
    public static ValidatorChain standard() {
        return new ValidatorChain(Arrays.asList(
                new SchemaValidator(),
                new DateConsistencyValidator(),
                new CounterpartyValidator()
        ));
    }

    @Override
    public void validate(CanonicalTrade trade) throws ValidationException {
        for (Validator v : chain) {
            v.validate(trade); // throws -> short-circuit
        }
    }
}
