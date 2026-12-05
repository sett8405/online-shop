package org.example.service.port;

import java.util.List;
import java.util.Optional;
import org.example.model.Category;

/**
 * Stores the product categories. {@link #findAll()} keeps the order of saving.
 */
public interface CategoryRepository {

    void save(Category category);

    Optional<Category> findById(String id);

    /**
     * Returns the category with {@code id}.
     *
     * @throws IllegalArgumentException if there is no such category
     */
    default Category getById(String id) {
        return findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
    }

    List<Category> findAll();
}
