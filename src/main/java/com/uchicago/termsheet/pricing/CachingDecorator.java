package com.uchicago.termsheet.pricing;

import com.uchicago.termsheet.canonical.Product;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class CachingDecorator extends PricingDecorator {

    private final ConcurrentMap<String, Double> cache = new ConcurrentHashMap<>();

    public CachingDecorator(PricingStrategy delegate) { super(delegate); }

    @Override protected String decoratorName() { return "cached"; }

    @Override
    public double price(Product product) {
        return cache.computeIfAbsent(product.getLegId(), k -> delegate.price(product));
    }
}
