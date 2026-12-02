package org.example.repository;

import org.example.model.Cart;

import java.util.Optional;

/**
 * Storage abstraction for user shopping carts.
 */
public interface CartRepository {

    void save(Cart cart);

    Optional<Cart> findByUserId(String userId);
}
