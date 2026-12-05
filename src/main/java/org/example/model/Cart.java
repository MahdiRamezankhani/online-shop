package org.example.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private final String userId;
    private final Map<String, CartItem> items;

    public Cart(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Cart owner ID cannot be empty.");
        }
        this.userId = userId;
        this.items = new LinkedHashMap<>();
    }

    public void addItem(Product product, int quantityToAdd) {
        if (product == null || !product.isActive()) {
            throw new IllegalArgumentException("Selected product is inactive or invalid.");
        }
        if (quantityToAdd < 1) {
            throw new IllegalArgumentException("Quantity to add must be at least 1.");
        }
        CartItem existing = items.get(product.getId());
        int updatedQuantity = (existing == null ? 0 : existing.getQuantity()) + quantityToAdd;

        if (updatedQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Selected quantity exceeds available stock.");
        }
        items.put(product.getId(), new CartItem(product, updatedQuantity));
    }

    public void updateQuantity(String productId, int newQuantity) {
        CartItem existing = items.get(productId);
        if (existing == null) {
            throw new IllegalArgumentException("Product does not exist in the shopping cart.");
        }
        if (newQuantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        Product product = existing.getProduct();
        if (!product.isActive() || newQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException("Requested quantity exceeds available product stock.");
        }
        items.put(productId, new CartItem(product, newQuantity));
    }

    public void removeItem(String productId) {
        if (!items.containsKey(productId)) {
            throw new IllegalArgumentException("Product does not exist in the shopping cart.");
        }
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public double calculateTotalAmount() {
        return items.values().stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    public int getTotalItemCount() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public String getUserId() {
        return userId;
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }
}
