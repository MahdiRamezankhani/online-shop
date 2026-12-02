package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class User {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String id;
    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;
    private final UserRole role;
    private boolean active;
    private final LocalDateTime createdAt;
    private final List<Address> addresses;

    public User(String id, String fullName, String email, String phone, String passwordHash, UserRole role) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if ((email == null || email.isBlank()) && (phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("User must provide either an email address or a phone number.");
        }
        if (email != null && !email.isBlank() && !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be empty.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.email = (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
        this.passwordHash = passwordHash;
        this.role = (role == null) ? UserRole.CUSTOMER : role;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.addresses = new ArrayList<>();
    }

    public boolean verifyPassword(String passwordHashToCheck) {
        return this.passwordHash.equals(passwordHashToCheck);
    }

    public void updatePasswordHash(String newPasswordHash) {
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException("New password cannot be empty.");
        }
        this.passwordHash = newPasswordHash;
    }

    public void updateProfile(String newFullName, String newEmail, String newPhone) {
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if ((newEmail == null || newEmail.isBlank()) && (newPhone == null || newPhone.isBlank())) {
            throw new IllegalArgumentException("Email and phone number cannot both be empty.");
        }
        if (newEmail != null && !newEmail.isBlank() && !EMAIL_PATTERN.matcher(newEmail.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.fullName = newFullName.trim();
        this.email = (newEmail == null || newEmail.isBlank()) ? null : newEmail.trim().toLowerCase();
        this.phone = (newPhone == null || newPhone.isBlank()) ? null : newPhone.trim();
    }

    public void addAddress(Address newAddress) {
        if (newAddress == null) {
            throw new IllegalArgumentException("Address cannot be null.");
        }
        if (newAddress.isDefaultAddress()) {
            clearDefaultAddresses();
        }
        addresses.add(newAddress);
    }

    public void updateAddress(String addressId, Address updatedAddress) {
        for (int i = 0; i < addresses.size(); i++) {
            if (addresses.get(i).getId().equals(addressId)) {
                if (updatedAddress.isDefaultAddress()) {
                    clearDefaultAddresses();
                }
                addresses.set(i, updatedAddress);
                return;
            }
        }
        throw new IllegalArgumentException("Address not found with ID: " + addressId);
    }

    public void removeAddress(String addressId) {
        boolean removed = addresses.removeIf(a -> a.getId().equals(addressId));
        if (!removed) {
            throw new IllegalArgumentException("Address not found with ID: " + addressId);
        }
    }

    public Optional<Address> findAddressById(String addressId) {
        return addresses.stream().filter(a -> a.getId().equals(addressId)).findFirst();
    }

    private void clearDefaultAddresses() {
        for (int i = 0; i < addresses.size(); i++) {
            Address current = addresses.get(i);
            if (current.isDefaultAddress()) {
                addresses.set(i, current.withDefault(false));
            }
        }
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public String toProfileSummary() {
        return String.format("ID: %s | Name: %s | Email: %s | Phone: %s | Role: %s | Addresses: %d",
                id, fullName, email != null ? email : "-", phone != null ? phone : "-", role, addresses.size());
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }
}
