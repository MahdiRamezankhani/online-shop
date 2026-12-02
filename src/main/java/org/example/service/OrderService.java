package org.example.service;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderService {
    private final Map<String, Order> ordersById = new LinkedHashMap<>();
    private final AuthService authService;
    private final CartService cartService;

    public OrderService(AuthService authService, CartService cartService) {
        this.authService = authService;
        this.cartService = cartService;
    }

    public double previewCheckoutTotal() {
        Cart cart = validateCartForCheckout();
        return cart.calculateTotalAmount();
    }

    public Order placeOrder(String addressId) {
        User user = authService.requireLoggedInUser();
        Cart cart = validateCartForCheckout();

        Address shippingAddress = user.findAddressById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("Selected shipping address does not belong to the current user."));

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            orderItems.add(new OrderItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    cartItem.getQuantity()
            ));
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Order order = new Order(orderId, user.getId(), orderItems, shippingAddress);
        ordersById.put(orderId, order);
        cart.clear();
        return order;
    }

    private Cart validateCartForCheckout() {
        Cart cart = cartService.getMyCart();
        if (cart.isEmpty()) {
            throw new IllegalStateException("Shopping cart is empty. Cannot proceed to checkout.");
        }
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (!product.isAvailableForPurchase(item.getQuantity())) {
                throw new IllegalStateException("Product '" + product.getName() + "' is no longer available in the requested quantity.");
            }
        }
        return cart;
    }

    public List<Order> getMyOrders() {
        User user = authService.requireLoggedInUser();
        return ordersById.values().stream()
                .filter(o -> o.getUserId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    public Order getMyOrderDetails(String orderId) {
        User user = authService.requireLoggedInUser();
        Order order = getOrderInternal(orderId);
        if (!order.getUserId().equals(user.getId())) {
            throw new IllegalStateException("Access denied: This order does not belong to your account.");
        }
        return order;
    }

    public Order getOrderInternal(String orderId) {
        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found with ID: " + orderId);
        }
        return order;
    }

    public List<Order> getAllOrdersForAdmin(OrderStatus statusFilter) {
        authService.requireAdminUser();
        return ordersById.values().stream()
                .filter(o -> statusFilter == null || o.getStatus() == statusFilter)
                .collect(Collectors.toList());
    }

    public boolean hasUserPurchasedProduct(String userId, String productId) {
        return ordersById.values().stream()
                .filter(o -> o.getUserId().equals(userId) && o.getStatus() == OrderStatus.PAID)
                .flatMap(o -> o.getItems().stream())
                .anyMatch(item -> item.getProductId().equals(productId));
    }
}
