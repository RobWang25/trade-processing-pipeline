package com.uchicago.termsheet.canonical;

import java.time.LocalDate;

/**
 * Fluent Builder for {@link CanonicalTrade}. Validation runs in {@link #build()}.
 *
 * <p>The Builder pattern is used here because trades have many optional and
 * order-independent fields, and we want construction to fail loudly with a
 * clear message rather than producing a half-initialized trade object.
 */
public final class CanonicalTradeBuilder {

    private String tradeId;
    private String book;
    private String counterparty;
    private LocalDate tradeDate;
    private Product product;

    public CanonicalTradeBuilder withTradeId(String tradeId) {
        this.tradeId = tradeId;
        return this;
    }

    public CanonicalTradeBuilder withBook(String book) {
        this.book = book;
        return this;
    }

    public CanonicalTradeBuilder withCounterparty(String counterparty) {
        this.counterparty = counterparty;
        return this;
    }

    public CanonicalTradeBuilder withTradeDate(LocalDate tradeDate) {
        this.tradeDate = tradeDate;
        return this;
    }

    public CanonicalTradeBuilder withProduct(Product product) {
        this.product = product;
        return this;
    }

    public CanonicalTrade build() {
        if (tradeId == null || tradeId.trim().isEmpty()) {
            throw new IllegalStateException("tradeId is required");
        }
        if (book == null || book.trim().isEmpty()) {
            throw new IllegalStateException("book is required");
        }
        if (counterparty == null || counterparty.trim().isEmpty()) {
            throw new IllegalStateException("counterparty is required");
        }
        if (tradeDate == null) {
            throw new IllegalStateException("tradeDate is required");
        }
        if (product == null) {
            throw new IllegalStateException("product is required");
        }
        if (product.getNotional() <= 0) {
            throw new IllegalStateException("notional must be positive, got "
                    + product.getNotional());
        }
        return new CanonicalTrade(tradeId, book, counterparty, tradeDate, product);
    }
}
