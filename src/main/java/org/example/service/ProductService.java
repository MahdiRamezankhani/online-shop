package org.example.service;

import org.example.model.Category;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.SortOption;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProductService {
    private static final int MAX_SEARCH_LENGTH = 100;

    private final Map<String, Product> productsById = new LinkedHashMap<>();
    private final CategoryService categoryService;
    private final AuthService authService;

    public ProductService(CategoryService categoryService, AuthService authService) {
        this.categoryService = categoryService;
        this.authService = authService;
    }

    public Product createProduct(String name, String brand, String description,
                                 double price, int stockQuantity, String categoryId, List<String> imageUrls) {
        authService.requireAdminUser();
        Category category = categoryService.getCategoryById(categoryId);
        String id = "PRD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Product product = new Product(id, name, brand, description, price, stockQuantity, category, imageUrls);
        productsById.put(id, product);
        return product;
    }

    public void updateProduct(String productId, String name, String brand, String description,
                              double price, int stockQuantity, String categoryId) {
        authService.requireAdminUser();
        Product product = getProductInternal(productId);
        Category category = categoryService.getCategoryById(categoryId);
        product.updateDetails(name, brand, description, price, stockQuantity, category);
    }

    public void deactivateProduct(String productId) {
        authService.requireAdminUser();
        Product product = getProductInternal(productId);
        product.deactivate();
    }

    public List<Product> getActiveProducts() {
        return productsById.values().stream()
                .filter(Product::isActive)
                .collect(Collectors.toList());
    }

    public Product getProductDetailsForCustomer(String productId) {
        Product product = getProductInternal(productId);
        if (!product.isActive()) {
            throw new IllegalStateException("This product is currently inactive and cannot be purchased.");
        }
        return product;
    }

    public Product getProductInternal(String productId) {
        Product product = productsById.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product does not exist with ID: " + productId);
        }
        return product;
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty.");
        }
        if (query.trim().length() > MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException("Search query cannot exceed " + MAX_SEARCH_LENGTH + " characters.");
        }
        String normalized = query.trim().toLowerCase();
        return getActiveProducts().stream()
                .filter(p -> p.getName().toLowerCase().contains(normalized)
                        || p.getDescription().toLowerCase().contains(normalized)
                        || p.getBrand().toLowerCase().contains(normalized))
                .collect(Collectors.toList());
    }

    public List<Product> filterProducts(ProductFilter filter) {
        if (filter.getCategoryId() != null && !filter.getCategoryId().isBlank()) {
            categoryService.getCategoryById(filter.getCategoryId());
        }
        return getActiveProducts().stream()
                .filter(p -> filter.getCategoryId() == null || filter.getCategoryId().isBlank()
                        || p.getCategory().getId().equals(filter.getCategoryId()))
                .filter(p -> filter.getMinPrice() == null || p.getPrice() >= filter.getMinPrice())
                .filter(p -> filter.getMaxPrice() == null || p.getPrice() <= filter.getMaxPrice())
                .filter(p -> filter.getBrand() == null || filter.getBrand().isBlank()
                        || p.getBrand().equalsIgnoreCase(filter.getBrand().trim()))
                .filter(p -> filter.getMinRating() == null || p.getAverageRating() >= filter.getMinRating())
                .filter(p -> !filter.isOnlyInStock() || p.getStockQuantity() > 0)
                .collect(Collectors.toList());
    }

    public List<Product> sortProducts(List<Product> sourceProducts, SortOption sortOption) {
        if (sortOption == null) {
            throw new IllegalArgumentException("Invalid sort option.");
        }
        List<Product> sorted = new ArrayList<>(sourceProducts);
        Comparator<Product> comparator = switch (sortOption) {
            case CHEAPEST -> Comparator.comparingDouble(Product::getPrice);
            case MOST_EXPENSIVE -> Comparator.comparingDouble(Product::getPrice).reversed();
            case NEWEST -> Comparator.comparing(Product::getCreatedAt).reversed();
            case MOST_POPULAR -> Comparator.comparingInt(Product::getSalesCount).reversed();
            case HIGHEST_RATED -> Comparator.comparingDouble(Product::getAverageRating).reversed();
        };
        sorted.sort(comparator);
        return sorted;
    }

    public List<Product> getProductsByCategory(String categoryId) {
        categoryService.getCategoryById(categoryId);
        return getActiveProducts().stream()
                .filter(p -> p.getCategory().getId().equals(categoryId))
                .collect(Collectors.toList());
    }

    public List<Product> getInventoryForAdmin() {
        authService.requireAdminUser();
        return new ArrayList<>(productsById.values());
    }

    public void adjustStockByAdmin(String productId, int delta) {
        authService.requireAdminUser();
        Product product = getProductInternal(productId);
        product.adjustStock(delta);
    }
}
