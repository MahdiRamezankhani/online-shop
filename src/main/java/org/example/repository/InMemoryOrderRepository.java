package org.example.repository;

import org.example.model.Order;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link OrderRepository} implementation used by the console application.
 */
public final class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> ordersById = new LinkedHashMap<>();

    @Override
    public void save(Order order) {
        Objects.requireNonNull(order, "Order cannot be null.");
        ordersById.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(ordersById.get(orderId));
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(ordersById.values());
    }
}
