package org.example.service;

import org.example.model.Product;

import java.util.List;

/**
 * Administrative product maintenance operations.
 */
public interface ProductManagement {

    Product createProduct(String name, String brand, String description,
                          double price, int stockQuantity, String categoryId, List<String> imageUrls);

    void updateProduct(String productId, String name, String brand, String description,
                       double price, int stockQuantity, String categoryId);

    void deactivateProduct(String productId);
}
