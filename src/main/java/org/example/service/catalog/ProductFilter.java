package org.example.service.catalog;

import org.example.model.Product;

/**
 * One condition that a product must meet to appear in a filtered list.
 *
 * <p>The catalog service combines any number of filters, so a new kind of filter is added as a
 * new class without changing the service (OCP).
 *
 * <p>Contract for every implementation (LSP): the values of a filter are checked in its
 * constructor; {@link #matches} accepts any active product, never throws and has no side
 * effects.
 */
public interface ProductFilter {

    boolean matches(Product product);
}
