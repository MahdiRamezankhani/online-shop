package org.example.service;

import java.util.UUID;

/**
 * Payment gateway simulator used by the console application and tests.
 *
 * <p>The desired outcome is supplied by the caller, replacing the hard-coded boolean that Phase 1
 * passed through {@code PaymentService}.</p>
 */
public final class SimulatedPaymentGateway implements PaymentGateway {

    private final boolean approve;

    public SimulatedPaymentGateway(boolean approve) {
        this.approve = approve;
    }

    @Override
    public PaymentAuthorization authorize(String orderId, double amount) {
        if (!approve) {
            return PaymentAuthorization.declined("Payment declined by gateway.");
        }
        String reference = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return PaymentAuthorization.approved(amount, reference);
    }
}
