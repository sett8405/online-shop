package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Money;
import org.example.model.Product;

/**
 * Orders products from the highest price to the lowest.
 */
public final class MostExpensiveFirst implements ProductSortStrategy {

    @Override
    public String name() {
        return "MOST_EXPENSIVE";
    }

    @Override
    public Comparator<Product> comparator() {
        return Comparator.comparing(Product::price, Money::compareTo).reversed();
    }
}
