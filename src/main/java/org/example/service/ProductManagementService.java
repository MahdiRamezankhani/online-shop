package org.example.service;

import org.example.model.Category;
import org.example.model.Product;
import org.example.repository.ProductRepository;
import org.example.security.CurrentUserProvider;

import java.util.List;
import java.util.UUID;

/**
 * Administrator product lifecycle: create, edit and deactivate products.
 */
public class ProductManagementService implements ProductManagement {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final CurrentUserProvider currentUserProvider;

    public ProductManagementService(ProductRepository productRepository,
                                    CategoryService categoryService,
                                    CurrentUserProvider currentUserProvider) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public Product createProduct(String name, String brand, String description,
                                 double price, int stockQuantity, String categoryId, List<String> imageUrls) {
        currentUserProvider.requireAdminUser();
        Category category = categoryService.getCategoryById(categoryId);
        String id = "PRD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Product product = new Product(id, name, brand, description, price, stockQuantity, category, imageUrls);
        productRepository.save(product);
        return product;
    }

    @Override
    public void updateProduct(String productId, String name, String brand, String description,
                              double price, int stockQuantity, String categoryId) {
        currentUserProvider.requireAdminUser();
        Product product = requireProduct(productId);
        Category category = categoryService.getCategoryById(categoryId);
        product.updateDetails(name, brand, description, price, stockQuantity, category);
    }

    @Override
    public void deactivateProduct(String productId) {
        currentUserProvider.requireAdminUser();
        requireProduct(productId).deactivate();
    }

    private Product requireProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist with ID: " + productId));
    }
}
