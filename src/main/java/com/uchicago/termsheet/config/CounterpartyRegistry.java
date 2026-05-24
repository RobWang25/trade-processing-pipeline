package com.uchicago.termsheet.config;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton registry of approved counterparties. Eager-initialization-on-first-use
 * Singleton via the holder idiom — thread-safe and lazy.
 */
public final class CounterpartyRegistry {

    private final Set<String> approved = ConcurrentHashMap.newKeySet();

    private CounterpartyRegistry() {
        // Seed with a few demo counterparties.
        approved.add("ACME-CORP");
        approved.add("GLOBEX");
        approved.add("INITECH");
        approved.add("STARK-IND");
    }

    private static final class Holder {
        static final CounterpartyRegistry INSTANCE = new CounterpartyRegistry();
    }

    public static CounterpartyRegistry getInstance() {
        return Holder.INSTANCE;
    }

    public boolean isApproved(String name) { return approved.contains(name); }
    public void add(String name) { approved.add(name); }
}
