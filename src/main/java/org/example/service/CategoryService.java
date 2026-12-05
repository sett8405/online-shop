package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.Category;
import org.example.service.port.CategoryRepository;

/**
 * Adds and shows the product categories.
 */
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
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
        if (categories.findById(category.id()).isPresent()) {
            throw new IllegalArgumentException("Category already exists: " + category.id());
        }
        categories.save(category);
    }

    public List<Category> getActiveCategories() {
        List<Category> result = new ArrayList<>();
        for (Category category : categories.findAll()) {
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
        return categories.getById(id);
    }
}
