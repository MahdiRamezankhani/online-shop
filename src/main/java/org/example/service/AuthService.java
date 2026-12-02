package org.example.service;

import org.example.model.User;
import org.example.model.UserRole;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class AuthService {
    private final Map<String, User> usersById = new LinkedHashMap<>();
    private User currentUser;

    public User register(String fullName, String email, String phone, String rawPassword, UserRole role) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        checkDuplicateIdentifier(email, phone, null);
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String passwordHash = hashPassword(rawPassword);
        User newUser = new User(userId, fullName, email, phone, passwordHash, role);
        usersById.put(newUser.getId(), newUser);
        return newUser;
    }

    public void checkDuplicateIdentifier(String email, String phone, String excludeUserId) {
        for (User existing : usersById.values()) {
            if (existing.getId().equals(excludeUserId)) {
                continue;
            }
            if (email != null && !email.isBlank()
                    && existing.getEmail() != null
                    && existing.getEmail().equalsIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("This email address is already registered.");
            }
            if (phone != null && !phone.isBlank()
                    && existing.getPhone() != null
                    && existing.getPhone().equals(phone.trim())) {
                throw new IllegalArgumentException("This phone number is already registered.");
            }
        }
    }

    public User login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Email/phone and password must not be empty.");
        }
        User user = findByIdentifier(identifier.trim());
        String hashedInput = hashPassword(rawPassword);
        if (user == null || !user.verifyPassword(hashedInput)) {
            throw new IllegalArgumentException("Invalid login credentials.");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("User account is deactivated.");
        }
        this.currentUser = user;
        return user;
    }

    public void logout() {
        if (this.currentUser == null) {
            throw new IllegalStateException("No user is currently logged in.");
        }
        this.currentUser = null;
    }

    public void recoverPassword(String identifier, String newRawPassword) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Email or phone number is required.");
        }
        if (newRawPassword == null || newRawPassword.isBlank()) {
            throw new IllegalArgumentException("New password cannot be empty.");
        }
        User user = findByIdentifier(identifier.trim());
        if (user == null) {
            throw new IllegalArgumentException("No account found with the provided email or phone number.");
        }
        user.updatePasswordHash(hashPassword(newRawPassword));
    }

    private User findByIdentifier(String identifier) {
        return usersById.values().stream()
                .filter(u -> (u.getEmail() != null && u.getEmail().equalsIgnoreCase(identifier))
                        || (u.getPhone() != null && u.getPhone().equals(identifier)))
                .findFirst()
                .orElse(null);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User requireLoggedInUser() {
        if (currentUser == null) {
            throw new IllegalStateException("Authentication required: Please log in first.");
        }
        return currentUser;
    }

    public User requireAdminUser() {
        User user = requireLoggedInUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Access denied: Administrator privileges required.");
        }
        return user;
    }

    private String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Failed to hash password.", e);
        }
    }
}
