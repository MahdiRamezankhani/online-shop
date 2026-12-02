package org.example.service;

import org.example.model.Address;
import org.example.model.User;

import java.util.List;
import java.util.UUID;

public class UserService {
    private final AuthService authService;

    public UserService(AuthService authService) {
        this.authService = authService;
    }

    public String viewProfile() {
        User user = authService.requireLoggedInUser();
        return user.toProfileSummary();
    }

    public void updateProfile(String fullName, String email, String phone) {
        User user = authService.requireLoggedInUser();
        authService.checkDuplicateIdentifier(email, phone, user.getId());
        user.updateProfile(fullName, email, phone);
    }

    public Address addAddress(String title, String recipientName, String phoneNumber,
                              String country, String city, String streetAddress,
                              String postalCode, boolean isDefault) {
        User user = authService.requireLoggedInUser();
        String addressId = "ADR-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Address address = new Address(addressId, title, recipientName, phoneNumber,
                country, city, streetAddress, postalCode, isDefault);
        user.addAddress(address);
        return address;
    }

    public void updateAddress(String addressId, String title, String recipientName, String phoneNumber,
                              String country, String city, String streetAddress,
                              String postalCode, boolean isDefault) {
        User user = authService.requireLoggedInUser();
        Address updated = new Address(addressId, title, recipientName, phoneNumber,
                country, city, streetAddress, postalCode, isDefault);
        user.updateAddress(addressId, updated);
    }

    public void removeAddress(String addressId) {
        User user = authService.requireLoggedInUser();
        user.removeAddress(addressId);
    }

    public List<Address> getUserAddresses() {
        User user = authService.requireLoggedInUser();
        return user.getAddresses();
    }
}
