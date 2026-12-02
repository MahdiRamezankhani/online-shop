package org.example.cli;

import org.example.model.User;
import org.example.model.UserRole;
import org.example.service.AuthService;

/**
 * Account use cases: registration, login, logout and password recovery.
 */
public class AccountMenu {

    private final AuthService authService;
    private final ConsoleIO io;

    public AccountMenu(AuthService authService, ConsoleIO io) {
        this.authService = authService;
        this.io = io;
    }

    public void register() {
        String name = io.readLine("Full Name: ");
        String email = io.readLine("Email (leave blank if using phone only): ");
        String phone = io.readLine("Phone Number (leave blank if using email only): ");
        String pass = io.readLine("Password: ");
        User user = authService.register(name, email, phone, pass, UserRole.CUSTOMER);
        io.println("Account created successfully. User ID: " + user.getId());
    }

    public void login() {
        String identifier = io.readLine("Email or Phone Number: ");
        String pass = io.readLine("Password: ");
        User user = authService.login(identifier, pass);
        io.println("Login successful. Welcome, " + user.getFullName() + "!");
    }

    public void logout() {
        authService.logout();
        io.println("Logged out successfully.");
    }

    public void recoverPassword() {
        String identifier = io.readLine("Registered Email or Phone Number: ");
        String newPass = io.readLine("New Password: ");
        authService.recoverPassword(identifier, newPass);
        io.println("Password recovered and updated successfully.");
    }
}
