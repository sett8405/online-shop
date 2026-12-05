package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Product;

/**
 * Orders products by average rating, highest first. Unrated products count as 0.
 */
public final class HighestRatedFirst implements ProductSortStrategy {

    @Override
    public String name() {
        return "HIGHEST_RATED";
    }

    @Override
    public Comparator<Product> comparator() {
        return Comparator.comparingDouble((Product p) -> p.averageRating().orElse(0))
                .reversed();
    }
}
