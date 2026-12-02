package org.example.service;

import org.example.model.User;
import org.example.model.UserRole;
import org.example.repository.UserRepository;
import org.example.security.CurrentUserProvider;
import org.example.security.PasswordHasher;

import java.util.UUID;

/**
 * Authentication use cases: registration, login, logout and password recovery.
 *
 * <p>Storage, password hashing and identifier uniqueness are delegated to collaborators. The
 * service owns only the authentication workflow and the current session.</p>
 */
public class AuthService implements CurrentUserProvider {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UniqueIdentifierChecker identifierChecker;
    private User currentUser;

    public AuthService(UserRepository userRepository,
                       PasswordHasher passwordHasher,
                       UniqueIdentifierChecker identifierChecker) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.identifierChecker = identifierChecker;
    }

    public User register(String fullName, String email, String phone, String rawPassword, UserRole role) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        identifierChecker.check(email, phone, null);
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String passwordHash = passwordHasher.hash(rawPassword);
        User newUser = new User(userId, fullName, email, phone, passwordHash, role);
        userRepository.save(newUser);
        return newUser;
    }

    public User login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Email/phone and password must not be empty.");
        }
        User user = findByIdentifier(identifier.trim());
        String hashedInput = passwordHasher.hash(rawPassword);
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
        user.updatePasswordHash(passwordHasher.hash(newRawPassword));
    }

    private User findByIdentifier(String identifier) {
        return userRepository.findAll().stream()
                .filter(user -> (user.getEmail() != null && user.getEmail().equalsIgnoreCase(identifier))
                        || (user.getPhone() != null && user.getPhone().equals(identifier)))
                .findFirst()
                .orElse(null);
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public User requireLoggedInUser() {
        if (currentUser == null) {
            throw new IllegalStateException("Authentication required: Please log in first.");
        }
        return currentUser;
    }

    @Override
    public User requireAdminUser() {
        User user = requireLoggedInUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Access denied: Administrator privileges required.");
        }
        return user;
    }
}
