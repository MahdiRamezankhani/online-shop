package org.example.cli;

import org.example.model.Order;
import org.example.model.OrderItem;

/**
 * Formats orders for the two real presentation contexts: customer detail view and admin summary.
 */
public final class OrderFormatter {

    private OrderFormatter() {
    }

    public static String formatCustomerDetail(Order order) {
        StringBuilder builder = new StringBuilder();
        builder.append(String.format("Order [%s] | Status: %s | Final Amount: $%.2f%n",
                order.getId(), order.getStatus(), order.getTotalAmount()));
        builder.append("Shipping Address: ").append(order.getShippingAddress().formatAddress())
                .append(System.lineSeparator());
        builder.append("Order Items:");
        for (OrderItem item : order.getItems()) {
            builder.append(String.format("%n  - %s | Qty: %d | Unit Price: $%.2f | Subtotal: $%.2f",
                    item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal()));
        }
        return builder.toString();
    }

    public static String formatAdminSummary(Order order) {
        return String.format("Order [%s] | UserID: %s | Items: %d | Total Amount: $%.2f | Status: %s",
                order.getId(), order.getUserId(), order.getItems().size(),
                order.getTotalAmount(), order.getStatus());
    }
}
