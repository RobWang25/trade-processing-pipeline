package com.uchicago.termsheet.validators;

import com.uchicago.termsheet.canonical.CanonicalTrade;

public final class SchemaValidator implements Validator {
    @Override
    public void validate(CanonicalTrade trade) throws ValidationException {
        if (trade.getProduct() == null) {
            throw new ValidationException("SCHEMA", "missing product tree");
        }
        if (trade.getProduct().getCurrency() == null
                || trade.getProduct().getCurrency().length() != 3) {
            throw new ValidationException("SCHEMA",
                    "currency must be a 3-letter ISO code");
        }
    }
}
