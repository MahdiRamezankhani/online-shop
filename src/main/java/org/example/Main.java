package org.example;

import org.example.cli.ConsoleApp;
import org.example.model.Category;
import org.example.model.UserRole;
import org.example.service.AuthService;
import org.example.service.CategoryService;
import org.example.service.ProductManagement;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ShopApplication app = new ShopApplication();
        seedInitialData(app);

        ConsoleApp cli = app.createConsoleApp(new Scanner(System.in));
        cli.start();
    }

    private static void seedInitialData(ShopApplication app) {
        AuthService authService = app.authService();
        CategoryService categoryService = app.categoryService();
        ProductManagement productManagement = app.productManagement();
        authService.register("System Admin", "admin@aut.ac.ir", "09120000000", "admin123", UserRole.ADMIN);
        authService.login("admin@aut.ac.ir", "admin123");

        Category electronicsCat = categoryService.createCategory("Electronics & Laptops", "Laptops, monitors, and hardware accessories");
        Category booksCat = categoryService.createCategory("Software Engineering Books", "Academic and programming reference books");

        productManagement.createProduct(
                "ASUS VivoBook 15 Laptop",
                "ASUS",
                "15.6-inch Full HD laptop ideal for software development",
                850.00,
                10,
                electronicsCat.getId(),
                List.of("asus-vivobook.jpg")
        );
        productManagement.createProduct(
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
