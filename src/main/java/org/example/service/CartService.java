package org.example.service;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;

import java.util.HashMap;
import java.util.Map;

public class CartService {
    private final Map<String, Cart> cartsByUserId = new HashMap<>();
    private final AuthService authService;
    private final ProductService productService;

    public CartService(AuthService authService, ProductService productService) {
        this.authService = authService;
        this.productService = productService;
    }

    public Cart getMyCart() {
        User currentUser = authService.requireLoggedInUser();
        return cartsByUserId.computeIfAbsent(currentUser.getId(), Cart::new);
    }

    public void addToCart(String productId, int quantity) {
        Cart cart = getMyCart();
        Product product = productService.getProductDetailsForCustomer(productId);
        cart.addItem(product, quantity);
    }

    public void updateQuantity(String productId, int newQuantity) {
        Cart cart = getMyCart();
        cart.updateQuantity(productId, newQuantity);
    }

    public void removeFromCart(String productId) {
        Cart cart = getMyCart();
        cart.removeItem(productId);
    }

    public void clearMyCart() {
        Cart cart = getMyCart();
        cart.clear();
    }
}
