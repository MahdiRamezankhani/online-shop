package org.example.service;

import org.example.model.Product;
import org.example.repository.ProductRepository;
import org.example.security.CurrentUserProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * Inventory use cases: administrative stock maintenance and purchase stock deduction.
 */
public class ProductInventoryService implements InventoryService {

    private final ProductRepository productRepository;
    private final CurrentUserProvider currentUserProvider;

    public ProductInventoryService(ProductRepository productRepository, CurrentUserProvider currentUserProvider) {
        this.productRepository = productRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public Product requireProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist with ID: " + productId));
    }

    @Override
    public List<Product> getInventoryForAdmin() {
        currentUserProvider.requireAdminUser();
        return new ArrayList<>(productRepository.findAll());
    }

    @Override
    public void adjustStockByAdmin(String productId, int delta) {
        currentUserProvider.requireAdminUser();
        requireProduct(productId).adjustStock(delta);
    }

    @Override
    public void decreaseStockForPurchase(String productId, int quantity) {
        requireProduct(productId).decreaseStockForPurchase(quantity);
    }
}
