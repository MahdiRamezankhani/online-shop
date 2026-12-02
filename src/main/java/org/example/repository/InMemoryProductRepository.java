package org.example.repository;

import org.example.model.Product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link ProductRepository} implementation used by the console application.
 */
public final class InMemoryProductRepository implements ProductRepository {

    private final Map<String, Product> productsById = new LinkedHashMap<>();

    @Override
    public void save(Product product) {
        Objects.requireNonNull(product, "Product cannot be null.");
        productsById.put(product.getId(), product);
    }

    @Override
    public Optional<Product> findById(String productId) {
        return Optional.ofNullable(productsById.get(productId));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(productsById.values());
    }
}
