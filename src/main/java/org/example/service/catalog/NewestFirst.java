package org.example.service.catalog;

import java.util.Comparator;
import org.example.model.Product;

/**
 * Orders products from the most recently created to the oldest.
 */
public final class NewestFirst implements ProductSortStrategy {

    @Override
    public String name() {
        return "NEWEST";
    }

    @Override
    public Comparator<Product> comparator() {
        return Comparator.comparing(Product::createdAt).reversed();
    }
}
