package org.example.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Category;

/**
 * Stores the product categories in memory and shows them.
 */
public class CategoryService {

    private final Map<String, Category> categories;

    public CategoryService() {
        this.categories = new LinkedHashMap<>();
    }

    /**
     * Adds a category. Used by {@code Main} to create the initial data.
     *
     * @throws IllegalArgumentException if a category with the same id already exists
     */
    public void addCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        if (categories.containsKey(category.id())) {
            throw new IllegalArgumentException("Category already exists: " + category.id());
        }
        categories.put(category.id(), category);
    }

    public List<Category> getActiveCategories() {
        List<Category> result = new ArrayList<>();
        for (Category category : categories.values()) {
            if (category.isActive()) {
                result.add(category);
            }
        }
        return result;
    }

    /**
     * Returns the category with {@code id}.
     *
     * @throws IllegalArgumentException if there is no such category
     */
    public Category getCategory(String id) {
        Category category = categories.get(id);
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + id);
        }
        return category;
    }
}
