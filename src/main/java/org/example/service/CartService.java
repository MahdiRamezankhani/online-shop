package org.example.service;

import org.example.model.Cart;
import org.example.model.Product;
import org.example.model.User;
import org.example.repository.CartRepository;
import org.example.security.CurrentUserProvider;

/**
 * Shopping-cart use cases for the authenticated customer.
 */
public class CartService {

    private final CartRepository cartRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ProductCatalog productCatalog;

    public CartService(CartRepository cartRepository,
                       CurrentUserProvider currentUserProvider,
                       ProductCatalog productCatalog) {
        this.cartRepository = cartRepository;
        this.currentUserProvider = currentUserProvider;
        this.productCatalog = productCatalog;
    }

    public Cart getMyCart() {
        User currentUser = currentUserProvider.requireLoggedInUser();
        return cartRepository.findByUserId(currentUser.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart(currentUser.getId());
                    cartRepository.save(cart);
                    return cart;
                });
    }

    public void addToCart(String productId, int quantity) {
        Cart cart = getMyCart();
        Product product = productCatalog.getProductDetailsForCustomer(productId);
        cart.addItem(product, quantity);
    }

    public void updateQuantity(String productId, int newQuantity) {
        getMyCart().updateQuantity(productId, newQuantity);
    }

    public void removeFromCart(String productId) {
        getMyCart().removeItem(productId);
    }

    public void clearMyCart() {
        getMyCart().clear();
    }
}
