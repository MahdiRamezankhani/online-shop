package org.example.repository;

import org.example.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for {@link Product} aggregates.
 */
public interface ProductRepository {

    void save(Product product);

    Optional<Product> findById(String productId);

    List<Product> findAll();
}
