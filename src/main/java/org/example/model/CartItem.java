package org.example.model;

import java.util.Objects;

public final class CartItem {
    private final Product product;
    private final int quantity;

    public CartItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Cart item quantity must be at least 1.");
        }
        this.product = product;
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CartItem cartItem)) {
            return false;
        }
        return quantity == cartItem.quantity
                && product.getId().equals(cartItem.product.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(product.getId(), quantity);
    }
}
