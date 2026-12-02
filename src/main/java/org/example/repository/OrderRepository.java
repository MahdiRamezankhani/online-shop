package org.example.repository;

import org.example.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for {@link Order} aggregates.
 */
public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(String orderId);

    List<Order> findAll();
}
