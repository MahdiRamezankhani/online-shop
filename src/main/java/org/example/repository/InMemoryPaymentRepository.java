package org.example.repository;

import org.example.model.Payment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link PaymentRepository} implementation used by the console application.
 */
public final class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<String, Payment> paymentsById = new LinkedHashMap<>();

    @Override
    public void save(Payment payment) {
        Objects.requireNonNull(payment, "Payment cannot be null.");
        paymentsById.put(payment.getId(), payment);
    }

    @Override
    public Optional<Payment> findById(String paymentId) {
        return Optional.ofNullable(paymentsById.get(paymentId));
    }

    @Override
    public List<Payment> findByOrderId(String orderId) {
        return paymentsById.values().stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .toList();
    }

    @Override
    public List<Payment> findAll() {
        return List.copyOf(paymentsById.values());
    }
}
