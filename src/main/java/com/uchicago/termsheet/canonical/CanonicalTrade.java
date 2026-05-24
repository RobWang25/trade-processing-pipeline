package com.uchicago.termsheet.canonical;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * The canonical internal representation of a trade. All translators produce
 * this shape regardless of the input format. The product field is the root
 * of a Composite tree (may be a leaf or a multi-leg composite).
 */
public final class CanonicalTrade implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String tradeId;
    private final String book;
    private final String counterparty;
    private final LocalDate tradeDate;
    private final Product product;

    CanonicalTrade(String tradeId, String book, String counterparty,
                   LocalDate tradeDate, Product product) {
        this.tradeId = Objects.requireNonNull(tradeId, "tradeId");
        this.book = Objects.requireNonNull(book, "book");
        this.counterparty = Objects.requireNonNull(counterparty, "counterparty");
        this.tradeDate = Objects.requireNonNull(tradeDate, "tradeDate");
        this.product = Objects.requireNonNull(product, "product");
    }

    public String getTradeId() { return tradeId; }
    public String getBook() { return book; }
    public String getCounterparty() { return counterparty; }
    public LocalDate getTradeDate() { return tradeDate; }
    public Product getProduct() { return product; }

    /** Total notional across all legs. */
    public double getTotalNotional() {
        return product.getNotional();
    }

    @Override
    public String toString() {
        return "CanonicalTrade[id=" + tradeId + " book=" + book
                + " ccp=" + counterparty + " notional=" + getTotalNotional() + "]";
    }
}
