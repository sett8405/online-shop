package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Product;

/**
 * One way of ordering the product list (Strategy pattern).
 *
 * <p>Replaces the {@code switch} over a sort-option enum: a new order is added as a new class
 * and registered in {@code Main}, and the catalog service does not change (OCP).
 *
 * <p>Contract for every implementation (LSP): {@link #name()} is a non-blank label;
 * {@link #comparator()} never returns {@code null} and its comparator never throws for active
 * products.
 */
public interface ProductSortStrategy {

    String name();

    Comparator<Product> comparator();
}
