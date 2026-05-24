package com.uchicago.termsheet.validators;

import com.uchicago.termsheet.canonical.CanonicalTrade;

import java.time.LocalDate;

public final class DateConsistencyValidator implements Validator {
    @Override
    public void validate(CanonicalTrade trade) throws ValidationException {
        if (trade.getTradeDate().isAfter(LocalDate.now().plusDays(1))) {
            throw new ValidationException("DATE",
                    "trade date " + trade.getTradeDate() + " is in the future");
        }
    }
}
