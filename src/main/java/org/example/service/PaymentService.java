package org.example.service;

import org.example.model.Order;
import org.example.model.OrderItem;
import org.example.model.Payment;
import org.example.model.Product;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class PaymentService {
    private final Map<String, Payment> paymentsById = new LinkedHashMap<>();
    private final AuthService authService;
    private final OrderService orderService;
    private final ProductService productService;

    public PaymentService(AuthService authService, OrderService orderService, ProductService productService) {
        this.authService = authService;
        this.orderService = orderService;
        this.productService = productService;
    }

    public Payment processOrderPayment(String orderId, boolean gatewaySuccess) {
        authService.requireLoggedInUser();
        Order order = orderService.getMyOrderDetails(orderId);

        if (!order.isPayable()) {
            throw new IllegalStateException("Order is already paid or not eligible for payment.");
        }

        double systemCalculatedAmount = order.getTotalAmount();
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Payment payment = new Payment(paymentId, order.getId(), systemCalculatedAmount);
        paymentsById.put(paymentId, payment);

        verifyGatewayCallback(payment, order, systemCalculatedAmount, gatewaySuccess);
        return payment;
    }

    public void verifyGatewayCallback(Payment payment, Order order,
                                      double gatewayConfirmedAmount, boolean gatewaySuccess) {
        if (!gatewaySuccess) {
            payment.markFailed("Payment declined by gateway.");
            return;
        }
        if (Double.compare(payment.getAmount(), order.getTotalAmount()) != 0
                || Double.compare(gatewayConfirmedAmount, order.getTotalAmount()) != 0) {
            payment.markFailed("Payment amount mismatch.");
            throw new IllegalStateException("Verified gateway amount does not match the order total.");
        }

        for (OrderItem item : order.getItems()) {
            Product product = productService.getProductInternal(item.getProductId());
            product.decreaseStockForPurchase(item.getQuantity());
        }

        payment.markSuccess("REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.markAsPaid();
    }
}
