package org.example.service.catalog;

import org.example.model.Product;
import org.example.model.Rating;

/**
 * Keeps the products whose average rating is at least a minimum. A product with no rating
 * does not match.
 */
public final class MinimumRatingFilter implements ProductFilter {

    private final Rating minimum;

    public MinimumRatingFilter(Rating minimum) {
        if (minimum == null) {
            throw new IllegalArgumentException("Minimum rating is required.");
        }
        this.minimum = minimum;
    }

    @Override
    public boolean matches(Product product) {
        return product.averageRating().orElse(0) >= minimum.score();
    }
}
