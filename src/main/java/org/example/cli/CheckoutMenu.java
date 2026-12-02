package org.example.cli;

import org.example.model.Address;
import org.example.model.Order;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.service.CheckoutService;
import org.example.service.OrderQueryService;
import org.example.service.PaymentService;
import org.example.service.UserService;

import java.util.List;

/**
 * Checkout and payment menu.
 */
public class CheckoutMenu {

    private final CheckoutService checkoutService;
    private final OrderQueryService orderQueryService;
    private final UserService userService;
    private final PaymentService paymentService;
    private final ConsoleIO io;

    public CheckoutMenu(CheckoutService checkoutService, OrderQueryService orderQueryService,
                        UserService userService, PaymentService paymentService, ConsoleIO io) {
        this.checkoutService = checkoutService;
        this.orderQueryService = orderQueryService;
        this.userService = userService;
        this.paymentService = paymentService;
        this.io = io;
    }

    public void show() {
        io.println("1. Start Checkout & Place Order  2. Pay for an Order");
        String sub = io.readTrimmed();
        if ("1".equals(sub)) {
            placeOrder();
        } else if ("2".equals(sub)) {
            payForOrder();
        }
    }

    private void placeOrder() {
        double total = checkoutService.previewCheckoutTotal();
        io.printf("System Calculated Final Amount: $%.2f%n", total);
        List<Address> addresses = userService.getUserAddresses();
        if (addresses.isEmpty()) {
            io.println("Please add a shipping address in your profile first.");
            return;
        }
        addresses.forEach(address -> io.println(address.formatAddress()));
        String addressId = io.readTrimmed("Enter Shipping Address ID: ");
        Order order = checkoutService.placeOrder(addressId);
        io.printf("Order placed successfully! Order ID: %s | Payable Amount: $%.2f%n",
                order.getId(), order.getTotalAmount());
    }

    private void payForOrder() {
        String orderId = io.readTrimmed("Enter Order ID: ");
        Order order = orderQueryService.getMyOrderDetails(orderId);
        io.printf("Order Final Amount to Pay: $%.2f%n", order.getTotalAmount());
        boolean success = "1".equals(io.readTrimmed("Simulate Gateway Outcome (1: Success / 2: Failure): "));
        Payment payment = paymentService.processOrderPayment(orderId, success);
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            io.println("Payment Successful! Gateway Reference: " + payment.getGatewayReference());
        } else {
            io.println("Payment Failed. Order status remains PENDING_PAYMENT; you may retry payment.");
        }
    }
}
