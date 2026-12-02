package org.example.service;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.User;
import org.example.repository.OrderRepository;
import org.example.security.CurrentUserProvider;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Read-side order use cases for customers and administrators.
 */
public class OrderQueryService {

    private final CurrentUserProvider currentUserProvider;
    private final OrderRepository orderRepository;

    public OrderQueryService(CurrentUserProvider currentUserProvider, OrderRepository orderRepository) {
        this.currentUserProvider = currentUserProvider;
        this.orderRepository = orderRepository;
    }

    public List<Order> getMyOrders() {
        User user = currentUserProvider.requireLoggedInUser();
        return orderRepository.findAll().stream()
                .filter(order -> order.getUserId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    public Order getMyOrderDetails(String orderId) {
        User user = currentUserProvider.requireLoggedInUser();
        Order order = requireOrder(orderId);
        if (!order.getUserId().equals(user.getId())) {
            throw new IllegalStateException("Access denied: This order does not belong to your account.");
        }
        return order;
    }

    public List<Order> getAllOrdersForAdmin(OrderStatus statusFilter) {
        currentUserProvider.requireAdminUser();
        return orderRepository.findAll().stream()
                .filter(order -> statusFilter == null || order.getStatus() == statusFilter)
                .collect(Collectors.toList());
    }

    public boolean hasUserPurchasedProduct(String userId, String productId) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getUserId().equals(userId) && order.getStatus() == OrderStatus.PAID)
                .flatMap(order -> order.getItems().stream())
                .anyMatch(item -> item.getProductId().equals(productId));
    }

    private Order requireOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
    }
}
