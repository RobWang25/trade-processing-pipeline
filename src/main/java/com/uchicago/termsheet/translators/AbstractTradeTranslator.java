package com.uchicago.termsheet.translators;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Template Method. The shape of "translate raw bytes to canonical trade" is
 * fixed in {@link #translate(String)}; format-specific steps are deferred
 * to subclasses via {@link #parse(String)} and {@link #toCanonical(Object)}.
 *
 * <p>{@code <RAW>} is whatever intermediate type the format-specific parser
 * produces (a Jackson tree, a String[], a parsed XML doc, etc.).
 */
public abstract class AbstractTradeTranslator<RAW> {

    private static final Logger log = LoggerFactory.getLogger(AbstractTradeTranslator.class);

    /** Final — the algorithm's structure is fixed by the Template Method. */
    public final CanonicalTrade translate(String body) throws TranslationException {
        log.debug("translating with {}", getClass().getSimpleName());
        RAW raw = parse(body);
        validateStructure(raw);
        return toCanonical(raw);
    }

    /** Format-specific: turn raw text into the format's natural intermediate type. */
    protected abstract RAW parse(String body) throws TranslationException;

    /** Format-specific: map the intermediate type to the canonical form. */
    protected abstract CanonicalTrade toCanonical(RAW raw) throws TranslationException;

    /** Hook with a no-op default — subclasses override to add structural checks. */
    protected void validateStructure(RAW raw) throws TranslationException { }
}
