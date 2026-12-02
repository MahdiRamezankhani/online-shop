package org.example.cli;

import org.example.model.User;
import org.example.security.CurrentUserProvider;

/**
 * Application shell: owns the main menu loop and delegates each option to a focused menu class.
 */
public class ConsoleApp {

    private final ConsoleIO io;
    private final CurrentUserProvider currentUserProvider;
    private final AccountMenu accountMenu;
    private final ProfileMenu profileMenu;
    private final CatalogMenu catalogMenu;
    private final CartMenu cartMenu;
    private final CheckoutMenu checkoutMenu;
    private final OrderMenu orderMenu;
    private final ReviewMenu reviewMenu;
    private final AdminMenu adminMenu;

    public ConsoleApp(ConsoleIO io,
                      CurrentUserProvider currentUserProvider,
                      AccountMenu accountMenu,
                      ProfileMenu profileMenu,
                      CatalogMenu catalogMenu,
                      CartMenu cartMenu,
                      CheckoutMenu checkoutMenu,
                      OrderMenu orderMenu,
                      ReviewMenu reviewMenu,
                      AdminMenu adminMenu) {
        this.io = io;
        this.currentUserProvider = currentUserProvider;
        this.accountMenu = accountMenu;
        this.profileMenu = profileMenu;
        this.catalogMenu = catalogMenu;
        this.cartMenu = cartMenu;
        this.checkoutMenu = checkoutMenu;
        this.orderMenu = orderMenu;
        this.reviewMenu = reviewMenu;
        this.adminMenu = adminMenu;
    }

    public void start() {
        io.println("=== Welcome to the Online Shop System ===");
        boolean running = true;
        while (running) {
            try {
                printMainMenu();
                String choice = io.readTrimmed();
                switch (choice) {
                    case "1" -> accountMenu.register();
                    case "2" -> accountMenu.login();
                    case "3" -> accountMenu.logout();
                    case "4" -> accountMenu.recoverPassword();
                    case "5" -> profileMenu.show();
                    case "6" -> catalogMenu.show();
                    case "7" -> cartMenu.show();
                    case "8" -> checkoutMenu.show();
                    case "9" -> orderMenu.show();
                    case "10" -> reviewMenu.show();
                    case "11" -> adminMenu.show();
                    case "0" -> {
                        running = false;
                        io.println("Exiting application. Goodbye!");
                    }
                    default -> io.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                io.println("[ERROR]: " + e.getMessage());
            }
        }
    }

    private void printMainMenu() {
        User current = currentUserProvider.getCurrentUser();
        String status = (current == null) ? "Guest" : current.getFullName() + " (" + current.getRole() + ")";
        io.println();
        io.println("------------------------------------------------------------");
        io.println("Current User: " + status);
        io.println("1. Register (US-01)               2. Login (US-02)                3. Logout (US-03)");
        io.println("4. Recover Password (US-04)       5. Profile & Addresses (US-05..07)");
        io.println("6. Products & Categories (US-08..14)                              7. Shopping Cart (US-15..19)");
        io.println("8. Checkout & Payment (US-20..25)                                 9. My Orders (US-26..27)");
        io.println("10. Reviews & Ratings (US-30..32)                                 11. Admin Panel (US-28..29, 33..36)");
        io.println("0. Exit");
        io.print("Select an option: ");
    }
}
