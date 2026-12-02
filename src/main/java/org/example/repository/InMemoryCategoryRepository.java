package org.example.repository;

import org.example.model.Category;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link CategoryRepository} implementation used by the console application.
 */
public final class InMemoryCategoryRepository implements CategoryRepository {

    private final Map<String, Category> categoriesById = new LinkedHashMap<>();

    @Override
    public void save(Category category) {
        Objects.requireNonNull(category, "Category cannot be null.");
        categoriesById.put(category.getId(), category);
    }

    @Override
    public Optional<Category> findById(String categoryId) {
        return Optional.ofNullable(categoriesById.get(categoryId));
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(categoriesById.values());
    }
}
