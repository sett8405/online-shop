package org.example.infrastructure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.Category;
import org.example.service.port.CategoryRepository;

/**
 * Keeps categories in memory, in the order they were saved.
 */
public class InMemoryCategoryRepository implements CategoryRepository {

    private final Map<String, Category> categories = new LinkedHashMap<>();

    @Override
    public void save(Category category) {
        categories.put(category.id(), category);
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(categories.values());
    }
}
