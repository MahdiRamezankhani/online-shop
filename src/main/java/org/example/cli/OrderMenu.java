package org.example.cli;

import org.example.model.Order;
import org.example.service.OrderQueryService;

import java.util.List;

/**
 * Customer order-history menu.
 */
public class OrderMenu {

    private final OrderQueryService orderQueryService;
    private final ConsoleIO io;

    public OrderMenu(OrderQueryService orderQueryService, ConsoleIO io) {
        this.orderQueryService = orderQueryService;
        this.io = io;
    }

    public void show() {
        io.println("1. View My Orders  2. View Order Details");
        String sub = io.readTrimmed();
        if ("1".equals(sub)) {
            listOrders();
        } else if ("2".equals(sub)) {
            showOrderDetails();
        }
    }

    private void listOrders() {
        List<Order> orders = orderQueryService.getMyOrders();
        if (orders.isEmpty()) {
            io.println("You have no past orders.");
            return;
        }
        orders.forEach(order -> io.printf("[%s] Total: $%.2f | Status: %s%n",
                order.getId(), order.getTotalAmount(), order.getStatus()));
    }

    private void showOrderDetails() {
        String orderId = io.readTrimmed("Order ID: ");
        Order order = orderQueryService.getMyOrderDetails(orderId);
        io.println(OrderFormatter.formatCustomerDetail(order));
    }
}
