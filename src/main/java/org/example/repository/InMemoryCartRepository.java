package org.example.repository;

import org.example.model.Cart;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link CartRepository} implementation used by the console application.
 */
public final class InMemoryCartRepository implements CartRepository {

    private final Map<String, Cart> cartsByUserId = new HashMap<>();

    @Override
    public void save(Cart cart) {
        Objects.requireNonNull(cart, "Cart cannot be null.");
        cartsByUserId.put(cart.getUserId(), cart);
    }

    @Override
    public Optional<Cart> findByUserId(String userId) {
        return Optional.ofNullable(cartsByUserId.get(userId));
    }
}
