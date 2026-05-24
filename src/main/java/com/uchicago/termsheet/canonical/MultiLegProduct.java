package com.uchicago.termsheet.canonical;

import com.uchicago.termsheet.risk.RiskVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite node. Holds child products and delegates Visitor dispatch
 * recursively. Notional is the sum of children — clients of the Product
 * interface don't need to know whether they hold a leaf or a composite.
 */
public final class MultiLegProduct implements Product {

    private static final long serialVersionUID = 1L;

    private final String legId;
    private final String currency;
    private final ArrayList<Product> children;

    public MultiLegProduct(String legId, String currency, List<Product> children) {
        this.legId = legId;
        this.currency = currency;
        this.children = new ArrayList<>(children);
    }

    public List<Product> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override public String getLegId() { return legId; }
    @Override public String getCurrency() { return currency; }

    @Override
    public double getNotional() {
        return children.stream().mapToDouble(Product::getNotional).sum();
    }

    @Override
    public void accept(RiskVisitor visitor) {
        // Visit self first (composite-level hooks), then recurse into children.
        visitor.visit(this);
        for (Product child : children) {
            child.accept(visitor);
        }
    }
}
