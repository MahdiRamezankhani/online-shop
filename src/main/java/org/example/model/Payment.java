package org.example.model;

import java.time.LocalDateTime;

public class Payment {
    private final String id;
    private final String orderId;
    private final double amount;
    private PaymentStatus status;
    private String gatewayReference;
    private final LocalDateTime timestamp;

    public Payment(String id, String orderId, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative.");
        }
        this.id = id;
        this.orderId = orderId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.timestamp = LocalDateTime.now();
    }

    public void markSuccess(String gatewayReference) {
        if (this.status == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("This payment has already been confirmed as successful.");
        }
        this.status = PaymentStatus.SUCCESS;
        this.gatewayReference = gatewayReference;
    }

    public void markFailed(String reason) {
        if (this.status == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("A successful payment cannot be marked as failed.");
        }
        this.status = PaymentStatus.FAILED;
        this.gatewayReference = reason;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
