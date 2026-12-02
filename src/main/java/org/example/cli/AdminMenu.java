package org.example.cli;

import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Product;
import org.example.service.InventoryService;
import org.example.service.OrderQueryService;
import org.example.service.ProductManagement;

import java.util.List;

/**
 * Administrator panel: inventory, product lifecycle and order monitoring.
 */
public class AdminMenu {

    private final ProductManagement productManagement;
    private final InventoryService inventoryService;
    private final OrderQueryService orderQueryService;
    private final ConsoleIO io;

    public AdminMenu(ProductManagement productManagement, InventoryService inventoryService,
                     OrderQueryService orderQueryService, ConsoleIO io) {
        this.productManagement = productManagement;
        this.inventoryService = inventoryService;
        this.orderQueryService = orderQueryService;
        this.io = io;
    }

    public void show() {
        io.println("Admin Panel: 1. View Inventory  2. Adjust Stock  3. Create Product  4. Edit Product  5. Deactivate Product  6. Manage Orders");
        String sub = io.readTrimmed();
        switch (sub) {
            case "1" -> viewInventory();
            case "2" -> adjustStock();
            case "3" -> createProduct();
            case "4" -> editProduct();
            case "5" -> deactivateProduct();
            case "6" -> manageOrders();
            default -> io.println("Invalid sub-option.");
        }
    }

    private void viewInventory() {
        inventoryService.getInventoryForAdmin().forEach(product -> io.printf(
                "[%s] %s | Price: $%.2f | Stock: %d | Active: %s%n",
                product.getId(), product.getName(), product.getPrice(),
                product.getStockQuantity(), product.isActive()));
    }

    private void adjustStock() {
        String productId = io.readTrimmed("Product ID: ");
        int delta = io.readInt("Stock Delta (e.g., +5 or -3): ");
        inventoryService.adjustStockByAdmin(productId, delta);
        io.println("Inventory updated successfully.");
    }

    private void createProduct() {
        String name = io.readLine("Product Name: ");
        String brand = io.readLine("Brand: ");
        String description = io.readLine("Description: ");
        double price = io.readDouble("Price: ");
        int stock = io.readInt("Initial Stock: ");
        String categoryId = io.readTrimmed("Category ID: ");
        Product product = productManagement.createProduct(name, brand, description, price, stock,
                categoryId, List.of());
        io.println("Product created with ID: " + product.getId());
    }

    private void editProduct() {
        String productId = io.readTrimmed("Product ID: ");
        String name = io.readLine("New Name: ");
        String brand = io.readLine("New Brand: ");
        String description = io.readLine("New Description: ");
        double price = io.readDouble("New Price: ");
        int stock = io.readInt("New Stock Quantity: ");
        String categoryId = io.readTrimmed("Category ID: ");
        productManagement.updateProduct(productId, name, brand, description, price, stock, categoryId);
        io.println("Product updated successfully.");
    }

    private void deactivateProduct() {
        String productId = io.readTrimmed("Product ID to deactivate: ");
        productManagement.deactivateProduct(productId);
        io.println("Product deactivated successfully.");
    }

    private void manageOrders() {
        String filter = io.readTrimmed("Filter by Status (1.ALL  2.PENDING_PAYMENT  3.PAID  4.CANCELLED): ");
        OrderStatus filterStatus = switch (filter) {
            case "2" -> OrderStatus.PENDING_PAYMENT;
            case "3" -> OrderStatus.PAID;
            case "4" -> OrderStatus.CANCELLED;
            default -> null;
        };
        List<Order> orders = orderQueryService.getAllOrdersForAdmin(filterStatus);
        if (orders.isEmpty()) {
            io.println("No orders found.");
        } else {
            orders.forEach(order -> io.println(OrderFormatter.formatAdminSummary(order)));
        }
    }
}
