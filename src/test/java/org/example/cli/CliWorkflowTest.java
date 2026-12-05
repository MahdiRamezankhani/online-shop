package org.example.cli;

import org.example.ShopApplication;
import org.example.model.Category;
import org.example.model.UserRole;
import org.example.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliWorkflowTest {

    private static final String CUSTOMER_EMAIL = "cli@shop.test";
    private static final String CUSTOMER_PASSWORD = "secret123";

    private ShopApplication app;

    @BeforeEach
    void setUp() {
        app = new ShopApplication();
        AuthService authService = app.authService();

        authService.register("System Admin", "admin@shop.test", "09120000000",
                "adminPass", UserRole.ADMIN);
        authService.login("admin@shop.test", "adminPass");
        Category category = app.categoryService().createCategory("Electronics", "Devices");
        app.productManagement().createProduct(
                "ASUS VivoBook 15 Laptop", "ASUS", "Development laptop",
                850.00, 10, category.getId(), List.of("asus.jpg"));
        authService.logout();
    }

    private String runCli(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8);
        ConsoleApp cli = app.createConsoleApp(new Scanner(input), printStream);
        cli.start();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void aGuestCanRegisterLogInBrowseAndExit() {
        String input = String.join("\n",
                "1", "CLI Customer", CUSTOMER_EMAIL, "09120000002", CUSTOMER_PASSWORD,
                "2", CUSTOMER_EMAIL, CUSTOMER_PASSWORD,
                "5", "1",
                "6", "1",
                "9", "1",
                "0", "");

        String output = runCli(input);

        assertTrue(output.contains("Account created successfully."));
        assertTrue(output.contains("Login successful. Welcome, CLI Customer!"));
        assertTrue(output.contains("Current User: CLI Customer (CUSTOMER)"));
        assertTrue(output.contains("ASUS VivoBook 15 Laptop"));
        assertTrue(output.contains("You have no past orders."));
        assertTrue(output.contains("Exiting application. Goodbye!"));
    }

    @Test
    void protectedOperationsRequireAuthentication() {
        String output = runCli(String.join("\n", "7", "1", "0", ""));

        assertTrue(output.contains("Authentication required: Please log in first."));
        assertFalse(output.contains("Your shopping cart is empty."));
    }

    @Test
    void invalidNumericInputIsReportedWithoutCrashing() {
        String input = String.join("\n",
                "2", CUSTOMER_EMAIL, CUSTOMER_PASSWORD,
                "6", "5", "abc",
                "0", "");

        String output = runCli(input);

        assertTrue(output.contains("Please enter a valid integer: 'abc'."));
        assertTrue(output.contains("Exiting application. Goodbye!"));
    }

    @Test
    void unknownMenuOptionsAreRejected() {
        String output = runCli(String.join("\n", "99", "0", ""));

        assertTrue(output.contains("Invalid option. Please try again."));
        assertTrue(output.contains("Exiting application. Goodbye!"));
    }
}
