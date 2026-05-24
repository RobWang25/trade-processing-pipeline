package com.uchicago.termsheet.translators;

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
 * Concrete translator for the CSV input format. Demonstrates that the
 * Template Method skeleton in {@link AbstractTradeTranslator} accommodates a
 * row-oriented format with no XML or JSON tree structure to lean on.
 *
 * <p>Expected layout: a header line with trade-level fields, followed by one
 * line per leg. Lines starting with {@code TRADE,} carry trade metadata;
 * lines starting with {@code LEG,} carry one leg each. A trade with multiple
 * LEG rows produces a {@link MultiLegProduct}; a trade with one LEG row
 * produces a leaf product directly.
 *
 * <pre>
 * TRADE,TRD-CSV-001,EQUITY-DERIV,STARK-IND,2026-04-28
 * LEG,leg-1,option,3000000,USD,CALL,TSLA,250,260,0.30,0.5
 * LEG,leg-2,cashflow,2000000,USD,0.05,12
 * </pre>
 */
public final class CsvTradeTranslator extends AbstractTradeTranslator<List<String[]>> {

    @Override
    protected List<String[]> parse(String body) throws TranslationException {
        try {
            List<String[]> rows = new ArrayList<>();
            for (String line : body.split("\\r?\\n")) {
                if (line.trim().isEmpty()) continue;
                rows.add(Arrays.stream(line.split(","))
                        .map(String::trim).toArray(String[]::new));
            }
            return rows;
        } catch (Exception e) {
            throw new TranslationException("invalid CSV: " + e.getMessage(), e);
        }
    }

    @Override
    protected void validateStructure(List<String[]> rows) throws TranslationException {
        if (rows.isEmpty() || !"TRADE".equals(rows.get(0)[0])) {
            throw new TranslationException("first CSV row must be a TRADE row");
        }
        if (rows.size() < 2) {
            throw new TranslationException("CSV must contain at least one LEG row");
        }
    }

    @Override
    protected CanonicalTrade toCanonical(List<String[]> rows) throws TranslationException {
        try {
            String[] header = rows.get(0);
            String tradeId = header[1];
            String book = header[2];
            String counterparty = header[3];
            LocalDate tradeDate = LocalDate.parse(header[4]);

            List<Product> legs = new ArrayList<>();
            String currency = "USD";
            for (int i = 1; i < rows.size(); i++) {
                String[] r = rows.get(i);
                if (!"LEG".equals(r[0])) continue;
                Product leg = parseLeg(r);
                legs.add(leg);
                currency = leg.getCurrency();
            }

            Product root = legs.size() == 1
                    ? legs.get(0)
                    : new MultiLegProduct("root", currency, legs);

            return new CanonicalTradeBuilder()
                    .withTradeId(tradeId).withBook(book)
                    .withCounterparty(counterparty)
                    .withTradeDate(tradeDate)
                    .withProduct(root)
                    .build();
        } catch (Exception e) {
            throw new TranslationException("failed to map CSV: " + e.getMessage(), e);
        }
    }

    /**
     * LEG,legId,type,notional,currency,...
     * option columns: kind,underlying,strike,spot,volatility,timeToExpiryYears
     * cashflow columns: rate,paymentMonths
     */
    private Product parseLeg(String[] r) throws TranslationException {
        String legId = r[1];
        String type = r[2];
        double notional = Double.parseDouble(r[3]);
        String currency = r[4];

        switch (type) {
            case "option":
                return new OptionLeg(
                        legId, notional, currency,
                        OptionLeg.Kind.valueOf(r[5].toUpperCase()),
                        r[6],
                        Double.parseDouble(r[7]),
                        Double.parseDouble(r[8]),
                        Double.parseDouble(r[9]),
                        Double.parseDouble(r[10]));
            case "cashflow":
                return new CashflowLeg(
                        legId, notional, currency,
                        Double.parseDouble(r[5]),
                        Integer.parseInt(r[6]));
            default:
                throw new TranslationException("unknown CSV leg type: " + type);
        }
    }
}
