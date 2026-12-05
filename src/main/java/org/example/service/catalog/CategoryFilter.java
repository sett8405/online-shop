package org.example.service.catalog;

import org.example.model.Category;
import org.example.model.Product;

/**
 * Keeps the products of one category.
 */
public final class CategoryFilter implements ProductFilter {

    private final String categoryId;

    /**
     * @param category an existing category (looking it up first rejects unknown ids)
     */
    public CategoryFilter(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.categoryId = category.id();
    }

    @Override
    public boolean matches(Product product) {
        return categoryId.equals(product.categoryId());
    }
}
