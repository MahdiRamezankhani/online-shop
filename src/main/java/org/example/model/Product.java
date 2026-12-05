package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Product {
    private final String id;
    private String name;
    private String brand;
    private String description;
    private double price;
    private int stockQuantity;
    private Category category;
    private final List<String> imageUrls;
    private final List<Review> reviews;
    private boolean active;
    private int salesCount;
    private final LocalDateTime createdAt;

    public Product(String id, String name, String brand, String description,
                   double price, int stockQuantity, Category category, List<String> imageUrls) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be empty.");
        }
        validateProductFields(name, price, stockQuantity, category);
        this.id = id.trim();
        this.name = name.trim();
        this.brand = (brand == null || brand.isBlank()) ? "Generic" : brand.trim();
        this.description = (description == null) ? "" : description.trim();
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrls = (imageUrls == null) ? new ArrayList<>() : new ArrayList<>(imageUrls);
        this.reviews = new ArrayList<>();
        this.active = true;
        this.salesCount = 0;
        this.createdAt = LocalDateTime.now();
    }

    private void validateProductFields(String name, double price, int stockQuantity, Category category) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Product price must be a finite, non-negative value.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Product stock quantity cannot be negative.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Product must belong to a valid category.");
        }
    }

    public void updateDetails(String name, String brand, String description,
                              double price, int stockQuantity, Category category) {
        validateProductFields(name, price, stockQuantity, category);
        this.name = name.trim();
        this.brand = (brand == null || brand.isBlank()) ? "Generic" : brand.trim();
        this.description = (description == null) ? "" : description.trim();
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public void adjustStock(int delta) {
        int newStock = this.stockQuantity + delta;
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be reduced below zero.");
        }
        this.stockQuantity = newStock;
    }

    public void decreaseStockForPurchase(int quantity) {
        if (!active) {
            throw new IllegalStateException("Inactive product cannot be purchased.");
        }
        if (quantity <= 0 || quantity > stockQuantity) {
            throw new IllegalArgumentException("Insufficient stock for product: " + name);
        }
        this.stockQuantity -= quantity;
        this.salesCount += quantity;
    }

    public boolean isAvailableForPurchase(int requestedQuantity) {
        return active && stockQuantity >= requestedQuantity && requestedQuantity > 0;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null.");
        }
        if (!review.isValid()) {
            throw new IllegalArgumentException("Only valid reviews can be attached to a product.");
        }
        this.reviews.add(review);
    }

    public double getAverageRating() {
        return reviews.stream()
                .filter(Review::isValid)
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public Category getCategory() {
        return category;
    }

    public List<String> getImageUrls() {
        return Collections.unmodifiableList(imageUrls);
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public boolean isActive() {
        return active;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
