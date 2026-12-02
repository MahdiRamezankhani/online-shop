package org.example.repository;

import org.example.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for {@link Category} aggregates.
 */
public interface CategoryRepository {

    void save(Category category);

    Optional<Category> findById(String categoryId);

    List<Category> findAll();
}
