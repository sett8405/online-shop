package org.example.service.catalog;

import org.example.model.Product;

/**
 * Keeps the products of one brand (ignoring case and surrounding spaces).
 */
public final class BrandFilter implements ProductFilter {

    private final String brand;

    public BrandFilter(String brand) {
        if (brand == null) {
            throw new IllegalArgumentException("Brand is required.");
        }
        this.brand = brand.trim();
    }

    @Override
    public boolean matches(Product product) {
        return brand.equalsIgnoreCase(product.brand());
    }
}
