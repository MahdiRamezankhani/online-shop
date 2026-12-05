package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final String id;
    private final String userId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final double totalAmount;
    private OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(String id, String userId, List<OrderItem> items, Address shippingAddress) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be empty.");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Order owner ID cannot be empty.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }
        if (shippingAddress == null) {
            throw new IllegalArgumentException("Shipping address is required.");
        }
        this.id = id;
        this.userId = userId;
        this.items = new ArrayList<>(items);
        this.shippingAddress = shippingAddress;
        this.totalAmount = this.items.stream().mapToDouble(OrderItem::getSubtotal).sum();
        this.status = OrderStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
    }

    public void markAsPaid() {
        if (this.status == OrderStatus.PAID) {
            throw new IllegalStateException("This order has already been paid.");
        }
        if (this.status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled order cannot be paid.");
        }
        this.status = OrderStatus.PAID;
    }

    public boolean isPayable() {
        return this.status == OrderStatus.PENDING_PAYMENT;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
