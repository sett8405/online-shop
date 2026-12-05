package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Product;

/**
 * Orders products by popularity: the number of customers who rated the product.
 */
public final class MostPopularFirst implements ProductSortStrategy {

    @Override
    public String name() {
        return "MOST_POPULAR";
    }

    @Override
    public Comparator<Product> comparator() {
        return Comparator.comparingInt((Product p) -> p.ratings().size()).reversed();
    }
}
