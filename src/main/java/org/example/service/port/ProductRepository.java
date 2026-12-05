package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.model.Product;

/**
 * Stores the products of the shop.
 *
 * <p>Contract: the repository keeps the saved instances themselves (not copies). Services must
 * copy a product before returning it to the user interface. {@link #findAll()} keeps the order
 * of saving.
 */
public interface ProductRepository {

    void save(Product product);

    Optional<Product> findById(String id);

    /**
     * Returns the stored product with {@code id}.
     *
     * @throws IllegalArgumentException if there is no such product
     */
    default Product getById(String id) {
        return findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    List<Product> findAll();

    int count();
}
