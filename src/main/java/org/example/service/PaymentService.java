package org.example.service;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.Product;
import org.example.repository.PaymentRepository;
import org.example.security.CurrentUserProvider;

import java.util.UUID;

/**
 * Payment use case: authorizes a charge through a {@link PaymentGateway}, verifies the confirmed
 * amount and, on success, deducts stock and marks the order as paid.
 */
public class PaymentService {

    private final CurrentUserProvider currentUserProvider;
    private final OrderQueryService orderQueryService;
    private final InventoryService inventoryService;
    private final PaymentRepository paymentRepository;

    public PaymentService(CurrentUserProvider currentUserProvider,
                          OrderQueryService orderQueryService,
                          InventoryService inventoryService,
                          PaymentRepository paymentRepository) {
        this.currentUserProvider = currentUserProvider;
        this.orderQueryService = orderQueryService;
        this.inventoryService = inventoryService;
        this.paymentRepository = paymentRepository;
    }

    /**
     * Processes a payment through the supplied gateway implementation.
     */
    public Payment processOrderPayment(String orderId, PaymentGateway gateway) {
        currentUserProvider.requireLoggedInUser();
        Order order = orderQueryService.getMyOrderDetails(orderId);

        if (!order.isPayable()) {
            throw new IllegalStateException("Order is already paid or not eligible for payment.");
        }

        double systemCalculatedAmount = order.getTotalAmount();
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Payment payment = new Payment(paymentId, order.getId(), systemCalculatedAmount);
        paymentRepository.save(payment);

        PaymentAuthorization authorization = gateway.authorize(order.getId(), systemCalculatedAmount);
        verifyGatewayCallback(payment, order, authorization);
        return payment;
    }

    /**
     * Backwards-compatible convenience overload that uses the built-in gateway simulator.
     */
    public Payment processOrderPayment(String orderId, boolean gatewaySuccess) {
        return processOrderPayment(orderId, new SimulatedPaymentGateway(gatewaySuccess));
    }

    private void verifyGatewayCallback(Payment payment, Order order, PaymentAuthorization authorization) {
        if (!authorization.approved()) {
            payment.markFailed(authorization.failureReason());
            return;
        }
        if (Double.compare(payment.getAmount(), order.getTotalAmount()) != 0
                || Double.compare(authorization.confirmedAmount(), order.getTotalAmount()) != 0) {
            payment.markFailed("Payment amount mismatch.");
            throw new IllegalStateException("Verified gateway amount does not match the order total.");
        }

        for (OrderItem item : order.getItems()) {
            Product product = inventoryService.requireProduct(item.getProductId());
            if (!product.isAvailableForPurchase(item.getQuantity())) {
                String reason = "Insufficient stock for product: " + product.getName();
                payment.markFailed(reason);
                throw new IllegalStateException(reason);
            }
        }

        for (OrderItem item : order.getItems()) {
            inventoryService.decreaseStockForPurchase(item.getProductId(), item.getQuantity());
        }

        payment.markSuccess(authorization.reference());
        order.markAsPaid();
    }
}
