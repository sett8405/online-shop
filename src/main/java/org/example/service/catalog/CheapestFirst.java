package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Money;
import org.example.model.Product;

/**
 * Orders products from the lowest price to the highest.
 */
public final class CheapestFirst implements ProductSortStrategy {

    @Override
    public String name() {
        return "CHEAPEST";
    }

    @Override
    public Comparator<Product> comparator() {
        return Comparator.comparing(Product::price, Money::compareTo);
    }
}
