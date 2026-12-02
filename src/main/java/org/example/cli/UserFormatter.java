package org.example.cli;

import org.example.model.User;

/**
 * Formats user profile information for the console.
 */
public final class UserFormatter {

    private UserFormatter() {
    }

    public static String formatProfile(User user) {
        return String.format("ID: %s | Name: %s | Email: %s | Phone: %s | Role: %s | Addresses: %d",
                user.getId(), user.getFullName(),
                user.getEmail() != null ? user.getEmail() : "-",
                user.getPhone() != null ? user.getPhone() : "-",
                user.getRole(), user.getAddresses().size());
    }
}
