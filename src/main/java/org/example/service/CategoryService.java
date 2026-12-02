package org.example.service;

import org.example.model.Category;
import org.example.repository.CategoryRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Category catalog use cases.
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public Category createCategory(String name, String description) {
        String id = "CAT-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Category category = new Category(id, name, description);
        categoryRepository.save(category);
        return category;
    }

    public List<Category> getActiveCategories() {
        return categoryRepository.findAll().stream()
                .filter(Category::isActive)
                .collect(Collectors.toList());
    }

    public Category getCategoryById(String categoryId) {
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null || !category.isActive()) {
            throw new IllegalArgumentException("Category not found or inactive: " + categoryId);
        }
        return category;
    }
}
