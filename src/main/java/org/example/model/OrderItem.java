package org.example.model;

import java.util.Objects;

public final class OrderItem {
    private final String productId;
    private final String productName;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String productId, String productName, double unitPrice, int quantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Order item product ID cannot be empty.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Order item product name cannot be empty.");
        }
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Order item unit price must be finite and non-negative.");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Order item quantity must be at least 1.");
        }
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OrderItem orderItem)) {
            return false;
        }
        return Double.compare(unitPrice, orderItem.unitPrice) == 0
                && quantity == orderItem.quantity
                && productId.equals(orderItem.productId)
                && productName.equals(orderItem.productName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, productName, unitPrice, quantity);
    }
}
