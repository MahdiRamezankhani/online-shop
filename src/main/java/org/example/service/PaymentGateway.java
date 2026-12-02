package org.example.service;

/**
 * Port for the external payment provider.
 *
 * <p>Payment processing depends on this abstraction rather than on a concrete gateway, so a real
 * provider can replace the simulator without modifying the payment workflow (DIP + OCP).</p>
 */
public interface PaymentGateway {

    PaymentAuthorization authorize(String orderId, double amount);
}
