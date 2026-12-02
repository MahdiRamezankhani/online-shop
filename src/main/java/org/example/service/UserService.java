package org.example.service;

import org.example.model.Address;
import org.example.model.User;
import org.example.security.CurrentUserProvider;

import java.util.List;
import java.util.UUID;

/**
 * Profile and shipping-address use cases for the currently authenticated user.
 */
public class UserService {

    private final CurrentUserProvider currentUserProvider;
    private final UniqueIdentifierChecker identifierChecker;

    public UserService(CurrentUserProvider currentUserProvider, UniqueIdentifierChecker identifierChecker) {
        this.currentUserProvider = currentUserProvider;
        this.identifierChecker = identifierChecker;
    }

    public User getProfile() {
        return currentUserProvider.requireLoggedInUser();
    }

    public void updateProfile(String fullName, String email, String phone) {
        User user = currentUserProvider.requireLoggedInUser();
        identifierChecker.check(email, phone, user.getId());
        user.updateProfile(fullName, email, phone);
    }

    public Address addAddress(String title, String recipientName, String phoneNumber,
                              String country, String city, String streetAddress,
                              String postalCode, boolean isDefault) {
        User user = currentUserProvider.requireLoggedInUser();
        String addressId = "ADR-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Address address = new Address(addressId, title, recipientName, phoneNumber,
                country, city, streetAddress, postalCode, isDefault);
        user.addAddress(address);
        return address;
    }

    public void updateAddress(String addressId, String title, String recipientName, String phoneNumber,
                              String country, String city, String streetAddress,
                              String postalCode, boolean isDefault) {
        User user = currentUserProvider.requireLoggedInUser();
        Address updated = new Address(addressId, title, recipientName, phoneNumber,
                country, city, streetAddress, postalCode, isDefault);
        user.updateAddress(addressId, updated);
    }

    public void removeAddress(String addressId) {
        User user = currentUserProvider.requireLoggedInUser();
        user.removeAddress(addressId);
    }

    public List<Address> getUserAddresses() {
        User user = currentUserProvider.requireLoggedInUser();
        return user.getAddresses();
    }
}
