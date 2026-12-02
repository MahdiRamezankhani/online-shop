package org.example.service;

import org.example.model.Category;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class CategoryService {
    private final Map<String, Category> categoriesById = new LinkedHashMap<>();

    public Category createCategory(String name, String description) {
        String id = "CAT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Category category = new Category(id, name, description);
        categoriesById.put(id, category);
        return category;
    }

    public List<Category> getActiveCategories() {
        return categoriesById.values().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    public Category getCategoryById(String categoryId) {
        Category category = categoriesById.get(categoryId);
        if (category == null || !category.isActive()) {
            throw new IllegalArgumentException("Category not found or inactive: " + categoryId);
        }
        return category;
    }
}
