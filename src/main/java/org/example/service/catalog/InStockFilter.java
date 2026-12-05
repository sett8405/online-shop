package org.example.service.catalog;

import org.example.model.Product;

/**
 * Keeps the products that have at least one item in stock.
 */
public final class InStockFilter implements ProductFilter {

    @Override
    public boolean matches(Product product) {
        return product.stock() > 0;
    }
}
