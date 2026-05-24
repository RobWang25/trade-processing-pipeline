package com.uchicago.termsheet.validators;

import com.uchicago.termsheet.canonical.CanonicalTrade;

/**
 * One link in the validation Chain of Responsibility. Each validator either
 * passes the trade through or short-circuits with a {@link ValidationException}.
 * The chain composition lives in {@link ValidatorChain}.
 */
public interface Validator {
    void validate(CanonicalTrade trade) throws ValidationException;
}
