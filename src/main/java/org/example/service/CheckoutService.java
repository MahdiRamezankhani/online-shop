package org.example.service;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Product;
import org.example.model.User;
import org.example.repository.OrderRepository;
import org.example.security.CurrentUserProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Checkout use case: validates the cart, snapshots its contents into an immutable order and clears
 * the cart.
 */
public class CheckoutService {

    private final CurrentUserProvider currentUserProvider;
    private final CartService cartService;
    private final OrderRepository orderRepository;

    public CheckoutService(CurrentUserProvider currentUserProvider,
                           CartService cartService,
                           OrderRepository orderRepository) {
        this.currentUserProvider = currentUserProvider;
        this.cartService = cartService;
        this.orderRepository = orderRepository;
    }

    public double previewCheckoutTotal() {
        return validateCartForCheckout().calculateTotalAmount();
    }

    public Order placeOrder(String addressId) {
        User user = currentUserProvider.requireLoggedInUser();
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
        orderRepository.save(order);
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
}
