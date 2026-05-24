package com.uchicago.termsheet.translators;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.canonical.CanonicalTradeBuilder;
import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.MultiLegProduct;
import com.uchicago.termsheet.canonical.OptionLeg;
import com.uchicago.termsheet.canonical.Product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Concrete translator for the JSON input format. Acts as an Object Adapter:
 * it consumes Jackson's {@link JsonNode} API and exposes our canonical model.
 */
public final class JsonTradeTranslator extends AbstractTradeTranslator<JsonNode> {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Override
    protected JsonNode parse(String body) throws TranslationException {
        try {
            return MAPPER.readTree(body);
        } catch (Exception e) {
            throw new TranslationException("invalid JSON: " + e.getMessage(), e);
        }
    }

    @Override
    protected void validateStructure(JsonNode raw) throws TranslationException {
        for (String f : Arrays.asList("tradeId", "book", "counterparty", "tradeDate", "product")) {
            if (!raw.hasNonNull(f)) {
                throw new TranslationException("missing required JSON field: " + f);
            }
        }
    }

    @Override
    protected CanonicalTrade toCanonical(JsonNode raw) throws TranslationException {
        try {
            return new CanonicalTradeBuilder()
                    .withTradeId(raw.get("tradeId").asText())
                    .withBook(raw.get("book").asText())
                    .withCounterparty(raw.get("counterparty").asText())
                    .withTradeDate(LocalDate.parse(raw.get("tradeDate").asText()))
                    .withProduct(buildProduct(raw.get("product")))
                    .build();
        } catch (Exception e) {
            throw new TranslationException("failed to map JSON: " + e.getMessage(), e);
        }
    }

    private Product buildProduct(JsonNode node) throws TranslationException {
        String type = node.get("type").asText();
        switch (type) {
            case "cashflow":
                return new CashflowLeg(
                        node.get("legId").asText(),
                        node.get("notional").asDouble(),
                        node.get("currency").asText(),
                        node.get("rate").asDouble(),
                        node.get("paymentMonths").asInt());
            case "option":
                return new OptionLeg(
                        node.get("legId").asText(),
                        node.get("notional").asDouble(),
                        node.get("currency").asText(),
                        OptionLeg.Kind.valueOf(node.get("kind").asText().toUpperCase()),
                        node.get("underlying").asText(),
                        node.get("strike").asDouble(),
                        node.get("spot").asDouble(),
                        node.get("volatility").asDouble(),
                        node.get("timeToExpiryYears").asDouble());
            case "composite": {
                List<Product> children = new ArrayList<>();
                for (JsonNode child : node.get("children")) {
                    children.add(buildProduct(child));
                }
                return new MultiLegProduct(
                        node.get("legId").asText(),
                        node.get("currency").asText(),
                        children);
            }
            default:
                throw new TranslationException("unknown product type: " + type);
        }
    }
}
