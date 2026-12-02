package org.example.cli;

import org.example.model.Address;
import org.example.model.Cart;
import org.example.model.CartItem;
import org.example.model.Order;
import org.example.model.OrderStatus;
import org.example.model.Payment;
import org.example.model.PaymentStatus;
import org.example.model.Product;
import org.example.model.ProductFilter;
import org.example.model.SortOption;
import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.OrderService;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.UserService;

import java.util.List;
import java.util.Scanner;

public class ShopCli {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final ReviewService reviewService;

    public ShopCli(AuthService authService, UserService userService, CategoryService categoryService,
                   ProductService productService, CartService cartService, OrderService orderService,
                   PaymentService paymentService, ReviewService reviewService) {
        this.authService = authService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.reviewService = reviewService;
    }

    public void start() {
        System.out.println("=== Welcome to the Online Shop System ===");
        boolean running = true;
        while (running) {
            try {
                printMainMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> handleRegister();
                    case "2" -> handleLogin();
                    case "3" -> handleLogout();
                    case "4" -> handlePasswordRecovery();
                    case "5" -> handleProfileAndAddresses();
                    case "6" -> handleCatalogAndCategories();
                    case "7" -> handleCartOperations();
                    case "8" -> handleCheckoutAndPayment();
                    case "9" -> handleOrderHistory();
                    case "10" -> handleReviews();
                    case "11" -> handleAdminPanel();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting application. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR]: " + e.getMessage());
            }
        }
    }

    private void printMainMenu() {
        User current = authService.getCurrentUser();
        String status = (current == null) ? "Guest" : current.getFullName() + " (" + current.getRole() + ")";
        System.out.println("\n------------------------------------------------------------");
        System.out.println("Current User: " + status);
        System.out.println("1. Register (US-01)               2. Login (US-02)                3. Logout (US-03)");
        System.out.println("4. Recover Password (US-04)       5. Profile & Addresses (US-05..07)");
        System.out.println("6. Products & Categories (US-08..14)                              7. Shopping Cart (US-15..19)");
        System.out.println("8. Checkout & Payment (US-20..25)                                 9. My Orders (US-26..27)");
        System.out.println("10. Reviews & Ratings (US-30..32)                                 11. Admin Panel (US-28..29, 33..36)");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }

    private void handleRegister() {
        System.out.print("Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Email (leave blank if using phone only): ");
        String email = scanner.nextLine();
        System.out.print("Phone Number (leave blank if using email only): ");
        String phone = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        User user = authService.register(name, email, phone, pass, UserRole.CUSTOMER);
        System.out.println("Account created successfully. User ID: " + user.getId());
    }

    private void handleLogin() {
        System.out.print("Email or Phone Number: ");
        String id = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        User user = authService.login(id, pass);
        System.out.println("Login successful. Welcome, " + user.getFullName() + "!");
    }

    private void handleLogout() {
        authService.logout();
        System.out.println("Logged out successfully.");
    }

    private void handlePasswordRecovery() {
        System.out.print("Registered Email or Phone Number: ");
        String id = scanner.nextLine();
        System.out.print("New Password: ");
        String newPass = scanner.nextLine();
        authService.recoverPassword(id, newPass);
        System.out.println("Password recovered and updated successfully.");
    }

    private void handleProfileAndAddresses() {
        System.out.println("1. View Profile  2. Edit Profile  3. Add Address  4. List Addresses  5. Update Address  6. Remove Address");
        String sub = scanner.nextLine().trim();
        switch (sub) {
            case "1" -> System.out.println(userService.viewProfile());
            case "2" -> {
                System.out.print("New Full Name: ");
                String name = scanner.nextLine();
                System.out.print("New Email: ");
                String email = scanner.nextLine();
                System.out.print("New Phone: ");
                String phone = scanner.nextLine();
                userService.updateProfile(name, email, phone);
                System.out.println("Profile updated successfully.");
            }
            case "3" -> {
                System.out.print("Address Title (e.g., Home, Office): ");
                String title = scanner.nextLine();
                System.out.print("Recipient Name: ");
                String recipient = scanner.nextLine();
                System.out.print("Phone Number: ");
                String phone = scanner.nextLine();
                System.out.print("Country: ");
                String country = scanner.nextLine();
                System.out.print("City: ");
                String city = scanner.nextLine();
                System.out.print("Street Address: ");
                String street = scanner.nextLine();
                System.out.print("Postal Code: ");
                String postal = scanner.nextLine();
                System.out.print("Set as default address? (y/n): ");
                boolean isDefault = "y".equalsIgnoreCase(scanner.nextLine().trim());
                Address addr = userService.addAddress(title, recipient, phone, country, city, street, postal, isDefault);
                System.out.println("Address added: " + addr.formatAddress());
            }
            case "4" -> {
                List<Address> addresses = userService.getUserAddresses();
                if (addresses.isEmpty()) {
                    System.out.println("No addresses registered.");
                } else {
                    addresses.forEach(a -> System.out.println(a.formatAddress()));
                }
            }
            case "5" -> {
                System.out.print("Address ID to update: ");
                String addrId = scanner.nextLine().trim();
                System.out.print("New Title: ");
                String title = scanner.nextLine();
                System.out.print("New Recipient Name: ");
                String recipient = scanner.nextLine();
                System.out.print("New Phone Number: ");
                String phone = scanner.nextLine();
                System.out.print("New Country: ");
                String country = scanner.nextLine();
                System.out.print("New City: ");
                String city = scanner.nextLine();
                System.out.print("New Street Address: ");
                String street = scanner.nextLine();
                System.out.print("New Postal Code: ");
                String postal = scanner.nextLine();
                System.out.print("Set as default address? (y/n): ");
                boolean isDefault = "y".equalsIgnoreCase(scanner.nextLine().trim());
                userService.updateAddress(addrId, title, recipient, phone, country, city, street, postal, isDefault);
                System.out.println("Address updated successfully.");
            }
            case "6" -> {
                System.out.print("Address ID to remove: ");
                userService.removeAddress(scanner.nextLine().trim());
                System.out.println("Address removed successfully.");
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private void handleCatalogAndCategories() {
        System.out.println("1. View Products  2. Product Details  3. Search  4. Filter  5. Sort  6. View Categories  7. Products by Category");
        String sub = scanner.nextLine().trim();
        switch (sub) {
            case "1" -> printProductList(productService.getActiveProducts());
            case "2" -> {
                System.out.print("Product ID: ");
                Product p = productService.getProductDetailsForCustomer(scanner.nextLine().trim());
                System.out.printf("ID: %s | Name: %s | Brand: %s | Price: $%.2f | Stock: %d | Category: %s | Avg Rating: %.1f%nDescription: %s%nImages: %s%n",
                        p.getId(), p.getName(), p.getBrand(), p.getPrice(), p.getStockQuantity(),
                        p.getCategory().getName(), p.getAverageRating(), p.getDescription(), p.getImageUrls());
                List<String> reviews = reviewService.getPublicReviewsForProduct(p.getId());
                if (!reviews.isEmpty()) {
                    System.out.println("Customer Reviews:");
                    reviews.forEach(r -> System.out.println("  * " + r));
                }
            }
            case "3" -> {
                System.out.print("Search query (max 100 chars): ");
                List<Product> results = productService.searchProducts(scanner.nextLine());
                if (results.isEmpty()) {
                    System.out.println("No matching products found.");
                } else {
                    printProductList(results);
                }
            }
            case "4" -> {
                System.out.print("Category ID (or leave blank): ");
                String catId = scanner.nextLine().trim();
                System.out.print("Min Price (or leave blank): ");
                String minS = scanner.nextLine().trim();
                System.out.print("Max Price (or leave blank): ");
                String maxS = scanner.nextLine().trim();
                System.out.print("Brand (or leave blank): ");
                String brand = scanner.nextLine().trim();
                System.out.print("Min Rating 1-5 (or leave blank): ");
                String ratingS = scanner.nextLine().trim();
                System.out.print("Only in-stock products? (y/n): ");
                boolean onlyInStock = "y".equalsIgnoreCase(scanner.nextLine().trim());

                Double min = minS.isEmpty() ? null : Double.parseDouble(minS);
                Double max = maxS.isEmpty() ? null : Double.parseDouble(maxS);
                Integer minRating = ratingS.isEmpty() ? null : Integer.parseInt(ratingS);
                ProductFilter filter = new ProductFilter(
                        catId.isEmpty() ? null : catId, min, max,
                        brand.isEmpty() ? null : brand, minRating, onlyInStock
                );
                printProductList(productService.filterProducts(filter));
            }
            case "5" -> {
                System.out.println("Sort by: 1.CHEAPEST  2.MOST_EXPENSIVE  3.NEWEST  4.MOST_POPULAR  5.HIGHEST_RATED");
                int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                if (idx < 0 || idx >= SortOption.values().length) {
                    throw new IllegalArgumentException("Selected sort option is not valid.");
                }
                SortOption option = SortOption.values()[idx];
                printProductList(productService.sortProducts(productService.getActiveProducts(), option));
            }
            case "6" -> categoryService.getActiveCategories()
                    .forEach(c -> System.out.printf("[%s] %s - %s%n", c.getId(), c.getName(), c.getDescription()));
            case "7" -> {
                System.out.print("Category ID: ");
                List<Product> list = productService.getProductsByCategory(scanner.nextLine().trim());
                if (list.isEmpty()) {
                    System.out.println("No active products found in this category.");
                } else {
                    printProductList(list);
                }
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private void printProductList(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products available to display.");
            return;
        }
        for (Product p : products) {
            System.out.printf("[%s] %s | Brand: %s | Price: $%.2f | Stock: %d | Rating: %.1f%n",
                    p.getId(), p.getName(), p.getBrand(), p.getPrice(), p.getStockQuantity(), p.getAverageRating());
        }
    }

    private void handleCartOperations() {
        System.out.println("1. View Cart  2. Add Item  3. Change Quantity  4. Remove Item  5. Clear Cart");
        String sub = scanner.nextLine().trim();
        switch (sub) {
            case "1" -> {
                Cart cart = cartService.getMyCart();
                if (cart.isEmpty()) {
                    System.out.println("Your shopping cart is empty.");
                } else {
                    for (CartItem item : cart.getItems()) {
                        System.out.printf("- [%s] %s | Qty: %d | Unit Price: $%.2f | Subtotal: $%.2f%n",
                                item.getProduct().getId(), item.getProduct().getName(),
                                item.getQuantity(), item.getProduct().getPrice(), item.getSubtotal());
                    }
                    System.out.printf("Total Cart Amount: $%.2f%n", cart.calculateTotalAmount());
                }
            }
            case "2" -> {
                System.out.print("Product ID: ");
                String pid = scanner.nextLine().trim();
                System.out.print("Quantity: ");
                int qty = Integer.parseInt(scanner.nextLine().trim());
                cartService.addToCart(pid, qty);
                System.out.println("Product added to shopping cart.");
            }
            case "3" -> {
                System.out.print("Product ID: ");
                String pid = scanner.nextLine().trim();
                System.out.print("New Quantity: ");
                int qty = Integer.parseInt(scanner.nextLine().trim());
                cartService.updateQuantity(pid, qty);
                System.out.println("Cart item quantity updated.");
            }
            case "4" -> {
                System.out.print("Product ID: ");
                cartService.removeFromCart(scanner.nextLine().trim());
                System.out.println("Product removed from shopping cart.");
            }
            case "5" -> {
                cartService.clearMyCart();
                System.out.println("Shopping cart cleared. Total items: 0, Total amount: $0.00");
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }

    private void handleCheckoutAndPayment() {
        System.out.println("1. Start Checkout & Place Order  2. Pay for an Order");
        String sub = scanner.nextLine().trim();
        if ("1".equals(sub)) {
            double total = orderService.previewCheckoutTotal();
            System.out.printf("System Calculated Final Amount: $%.2f%n", total);
            List<Address> addresses = userService.getUserAddresses();
            if (addresses.isEmpty()) {
                System.out.println("Please add a shipping address in your profile first.");
                return;
            }
            addresses.forEach(a -> System.out.println(a.formatAddress()));
            System.out.print("Enter Shipping Address ID: ");
            String addrId = scanner.nextLine().trim();
            Order order = orderService.placeOrder(addrId);
            System.out.printf("Order placed successfully! Order ID: %s | Payable Amount: $%.2f%n",
                    order.getId(), order.getTotalAmount());
        } else if ("2".equals(sub)) {
            System.out.print("Enter Order ID: ");
            String orderId = scanner.nextLine().trim();
            Order order = orderService.getMyOrderDetails(orderId);
            System.out.printf("Order Final Amount to Pay: $%.2f%n", order.getTotalAmount());
            System.out.print("Simulate Gateway Outcome (1: Success / 2: Failure): ");
            boolean ok = "1".equals(scanner.nextLine().trim());
            Payment payment = paymentService.processOrderPayment(orderId, ok);
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                System.out.println("Payment Successful! Gateway Reference: " + payment.getGatewayReference());
            } else {
                System.out.println("Payment Failed. Order status remains PENDING_PAYMENT; you may retry payment.");
            }
        }
    }

    private void handleOrderHistory() {
        System.out.println("1. View My Orders  2. View Order Details");
        String sub = scanner.nextLine().trim();
        if ("1".equals(sub)) {
            List<Order> orders = orderService.getMyOrders();
            if (orders.isEmpty()) {
                System.out.println("You have no past orders.");
            } else {
                orders.forEach(o -> System.out.printf("[%s] Total: $%.2f | Status: %s%n",
                        o.getId(), o.getTotalAmount(), o.getStatus()));
            }
        } else if ("2".equals(sub)) {
            System.out.print("Order ID: ");
            Order order = orderService.getMyOrderDetails(scanner.nextLine().trim());
            System.out.println(order.toCustomerDetailString());
        }
    }

    private void handleReviews() {
        System.out.println("1. Submit Review & Rating  2. View Product Reviews");
        String sub = scanner.nextLine().trim();
        if ("1".equals(sub)) {
            System.out.print("Product ID: ");
            String pid = scanner.nextLine().trim();
            System.out.print("Rating (1 to 5): ");
            int rating = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Review Comment: ");
            String comment = scanner.nextLine();
            reviewService.addReviewAndRating(pid, comment, rating);
            System.out.println("Your review and rating have been recorded.");
        } else if ("2".equals(sub)) {
            System.out.print("Product ID: ");
            List<String> reviews = reviewService.getPublicReviewsForProduct(scanner.nextLine().trim());
            if (reviews.isEmpty()) {
                System.out.println("No reviews submitted for this product yet.");
            } else {
                reviews.forEach(System.out::println);
            }
        }
    }

    private void handleAdminPanel() {
        System.out.println("Admin Panel: 1. View Inventory  2. Adjust Stock  3. Create Product  4. Edit Product  5. Deactivate Product  6. Manage Orders");
        String sub = scanner.nextLine().trim();
        switch (sub) {
            case "1" -> productService.getInventoryForAdmin().forEach(p ->
                    System.out.printf("[%s] %s | Price: $%.2f | Stock: %d | Active: %s%n",
                            p.getId(), p.getName(), p.getPrice(), p.getStockQuantity(), p.isActive()));
            case "2" -> {
                System.out.print("Product ID: ");
                String pid = scanner.nextLine().trim();
                System.out.print("Stock Delta (e.g., +5 or -3): ");
                int delta = Integer.parseInt(scanner.nextLine().trim());
                productService.adjustStockByAdmin(pid, delta);
                System.out.println("Inventory updated successfully.");
            }
            case "3" -> {
                System.out.print("Product Name: ");
                String name = scanner.nextLine();
                System.out.print("Brand: ");
                String brand = scanner.nextLine();
                System.out.print("Description: ");
                String desc = scanner.nextLine();
                System.out.print("Price: ");
                double price = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Initial Stock: ");
                int stock = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Category ID: ");
                String catId = scanner.nextLine().trim();
                Product p = productService.createProduct(name, brand, desc, price, stock, catId, List.of());
                System.out.println("Product created with ID: " + p.getId());
            }
            case "4" -> {
                System.out.print("Product ID: ");
                String pid = scanner.nextLine().trim();
                System.out.print("New Name: ");
                String name = scanner.nextLine();
                System.out.print("New Brand: ");
                String brand = scanner.nextLine();
                System.out.print("New Description: ");
                String desc = scanner.nextLine();
                System.out.print("New Price: ");
                double price = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("New Stock Quantity: ");
                int stock = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Category ID: ");
                String catId = scanner.nextLine().trim();
                productService.updateProduct(pid, name, brand, desc, price, stock, catId);
                System.out.println("Product updated successfully.");
            }
            case "5" -> {
                System.out.print("Product ID to deactivate: ");
                productService.deactivateProduct(scanner.nextLine().trim());
                System.out.println("Product deactivated successfully.");
            }
            case "6" -> {
                System.out.print("Filter by Status (1.ALL  2.PENDING_PAYMENT  3.PAID  4.CANCELLED): ");
                String f = scanner.nextLine().trim();
                OrderStatus filterStatus = switch (f) {
                    case "2" -> OrderStatus.PENDING_PAYMENT;
                    case "3" -> OrderStatus.PAID;
                    case "4" -> OrderStatus.CANCELLED;
                    default -> null;
                };
                List<Order> orders = orderService.getAllOrdersForAdmin(filterStatus);
                if (orders.isEmpty()) {
                    System.out.println("No orders found.");
                } else {
                    orders.forEach(o -> System.out.println(o.toAdminSummaryString()));
                }
            }
            default -> System.out.println("Invalid sub-option.");
        }
    }
}
