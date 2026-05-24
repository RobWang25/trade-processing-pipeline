package com.uchicago.termsheet.validators;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.config.CounterpartyRegistry;

public final class CounterpartyValidator implements Validator {
    @Override
    public void validate(CanonicalTrade trade) throws ValidationException {
        if (!CounterpartyRegistry.getInstance().isApproved(trade.getCounterparty())) {
            throw new ValidationException("COUNTERPARTY",
                    "counterparty not on approved list: " + trade.getCounterparty());
        }
    }
}
