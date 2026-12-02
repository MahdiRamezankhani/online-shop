package org.example.repository;

import org.example.model.Payment;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for {@link Payment} records.
 */
public interface PaymentRepository {

    void save(Payment payment);

    Optional<Payment> findById(String paymentId);

    List<Payment> findByOrderId(String orderId);

    List<Payment> findAll();
}
