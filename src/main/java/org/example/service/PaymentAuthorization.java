package org.example.service;

/**
 * Result of a gateway authorization attempt.
 *
 * @param approved         whether the gateway approved the charge
 * @param confirmedAmount  amount confirmed by the gateway
 * @param reference        gateway reference for an approved payment
 * @param failureReason    explanation for a declined payment
 */
public record PaymentAuthorization(boolean approved, double confirmedAmount,
                                   String reference, String failureReason) {

    public static PaymentAuthorization approved(double confirmedAmount, String reference) {
        return new PaymentAuthorization(true, confirmedAmount, reference, null);
    }

    public static PaymentAuthorization declined(String failureReason) {
        return new PaymentAuthorization(false, 0.0, null, failureReason);
    }
}
