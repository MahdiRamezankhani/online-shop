package org.example;

import org.example.cli.ShopCli;
import org.example.model.Category;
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

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        UserService userService = new UserService(authService);
        CategoryService categoryService = new CategoryService();
        ProductService productService = new ProductService(categoryService, authService);
        CartService cartService = new CartService(authService, productService);
        OrderService orderService = new OrderService(authService, cartService);
        PaymentService paymentService = new PaymentService(authService, orderService, productService);
        ReviewService reviewService = new ReviewService(authService, productService, orderService);

        seedInitialData(authService, categoryService, productService);

        ShopCli cli = new ShopCli(
                authService,
                userService,
                categoryService,
                productService,
                cartService,
                orderService,
                paymentService,
                reviewService
        );
        cli.start();
    }

    private static void seedInitialData(AuthService authService,
                                        CategoryService categoryService,
                                        ProductService productService) {
        authService.register("System Admin", "admin@aut.ac.ir", "09120000000", "admin123", UserRole.ADMIN);
        authService.login("admin@aut.ac.ir", "admin123");

        Category electronicsCat = categoryService.createCategory("Electronics & Laptops", "Laptops, monitors, and hardware accessories");
        Category booksCat = categoryService.createCategory("Software Engineering Books", "Academic and programming reference books");

        productService.createProduct(
                "ASUS VivoBook 15 Laptop",
                "ASUS",
                "15.6-inch Full HD laptop ideal for software development",
                850.00,
                10,
                electronicsCat.getId(),
                List.of("asus-vivobook.jpg")
        );
        productService.createProduct(
                "Clean Code: A Handbook of Agile Software Craftsmanship",
                "Prentice Hall",
                "Classic guide to writing clean, maintainable object-oriented code",
                45.00,
                25,
                booksCat.getId(),
                List.of("clean-code.jpg")
        );

        authService.logout();
        System.out.println("Initial seed data loaded. (Default Admin: admin@aut.ac.ir | Password: admin123)");
    }
}
