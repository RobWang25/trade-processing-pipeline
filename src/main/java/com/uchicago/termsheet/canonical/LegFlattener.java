package com.uchicago.termsheet.canonical;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Iterator over the leaf nodes of a Product Composite tree. Hides the tree
 * traversal from the Camel splitter, which only cares about a flat sequence.
 *
 * <p>An explicit Iterator makes the traversal pluggable: a future depth-first
 * vs breadth-first variant becomes a one-line swap at the splitter.
 */
public final class LegFlattener implements Iterable<Product> {

    private final Product root;

    public LegFlattener(Product root) { this.root = root; }

    @Override
    public Iterator<Product> iterator() {
        return new Iterator<Product>() {
            private final Deque<Product> stack = new ArrayDeque<>();
            { stack.push(root); }

            @Override public boolean hasNext() {
                advance();
                return !stack.isEmpty();
            }

            @Override public Product next() {
                advance();
                if (stack.isEmpty()) throw new NoSuchElementException();
                return stack.pop();
            }

            /** Ensure stack top is a leaf, expanding composites along the way. */
            private void advance() {
                while (!stack.isEmpty() && stack.peek() instanceof MultiLegProduct) {
                    MultiLegProduct comp = (MultiLegProduct) stack.pop();
                    // Push children so leftmost is processed first.
                    java.util.List<Product> kids = comp.getChildren();
                    for (int i = kids.size() - 1; i >= 0; i--) {
                        stack.push(kids.get(i));
                    }
                }
            }
        };
    }

    public int countLeaves() {
        int n = 0;
        for (Product ignored : this) n++;
        return n;
    }
}
