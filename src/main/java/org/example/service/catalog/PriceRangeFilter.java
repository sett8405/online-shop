package org.example.service.catalog;

import java.util.Optional;
import org.example.model.Money;
import org.example.model.Product;

/**
 * Keeps the products whose price is inside a range. An empty bound is not checked.
 */
public final class PriceRangeFilter implements ProductFilter {

    private final Optional<Money> minPrice;
    private final Optional<Money> maxPrice;

    /**
     * @throws IllegalArgumentException if both bounds are given and minPrice > maxPrice
     */
    public PriceRangeFilter(Optional<Money> minPrice, Optional<Money> maxPrice) {
        if (minPrice == null || maxPrice == null) {
            throw new IllegalArgumentException("Price bounds must not be null.");
        }
        if (minPrice.isPresent() && maxPrice.isPresent()
                && minPrice.get().compareTo(maxPrice.get()) > 0) {
            throw new IllegalArgumentException("Minimum price cannot be more than maximum price.");
        }
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    @Override
    public boolean matches(Product product) {
        return minPrice.map(min -> product.price().compareTo(min) >= 0).orElse(true)
                && maxPrice.map(max -> product.price().compareTo(max) <= 0).orElse(true);
    }
}
