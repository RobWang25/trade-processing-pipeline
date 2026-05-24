package com.uchicago.termsheet.routing;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.translators.AbstractTradeTranslator;
import com.uchicago.termsheet.translators.CsvTradeTranslator;
import com.uchicago.termsheet.translators.JsonTradeTranslator;
import com.uchicago.termsheet.translators.TranslationException;
import com.uchicago.termsheet.translators.XmlTradeTranslator;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import java.util.HashMap;
import java.util.Map;

/**
 * Camel processor backing the Content-Based Router stage. Selects a concrete
 * translator by the {@code format} header, runs it, and replaces the message
 * body with the resulting {@link CanonicalTrade}.
 *
 * <p>Translation failures are surfaced via the exchange's {@code translationError}
 * property so the Camel route can route them to the Invalid Message Channel.
 */
public final class TranslatorProcessor implements Processor {

    private final Map<String, AbstractTradeTranslator<?>> translators;

    public TranslatorProcessor() {
        Map<String, AbstractTradeTranslator<?>> m = new HashMap<>();
        m.put("xml", new XmlTradeTranslator());
        m.put("json", new JsonTradeTranslator());
        m.put("csv", new CsvTradeTranslator());
        this.translators = java.util.Collections.unmodifiableMap(m);
    }

    @Override
    public void process(Exchange exchange) throws Exception {
        String format = exchange.getIn().getHeader("format", String.class);
        AbstractTradeTranslator<?> t = translators.get(format);
        if (t == null) {
            throw new TranslationException("no translator for format: " + format);
        }
        String body = exchange.getIn().getBody(String.class);
        CanonicalTrade canonical = t.translate(body);
        exchange.getIn().setBody(canonical);
        exchange.getIn().setHeader("tradeId", canonical.getTradeId());
        exchange.getIn().setHeader("book", canonical.getBook());
    }
}
