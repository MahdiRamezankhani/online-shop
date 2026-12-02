package org.example.cli;

import org.example.model.Address;
import org.example.service.UserService;

import java.util.List;

/**
 * Profile and address management menu.
 */
public class ProfileMenu {

    private final UserService userService;
    private final ConsoleIO io;

    public ProfileMenu(UserService userService, ConsoleIO io) {
        this.userService = userService;
        this.io = io;
    }

    public void show() {
        io.println("1. View Profile  2. Edit Profile  3. Add Address  4. List Addresses  5. Update Address  6. Remove Address");
        String sub = io.readTrimmed();
        switch (sub) {
            case "1" -> io.println(UserFormatter.formatProfile(userService.getProfile()));
            case "2" -> editProfile();
            case "3" -> addAddress();
            case "4" -> listAddresses();
            case "5" -> updateAddress();
            case "6" -> removeAddress();
            default -> io.println("Invalid sub-option.");
        }
    }

    private void editProfile() {
        String name = io.readLine("New Full Name: ");
        String email = io.readLine("New Email: ");
        String phone = io.readLine("New Phone: ");
        userService.updateProfile(name, email, phone);
        io.println("Profile updated successfully.");
    }

    private void addAddress() {
        String title = io.readLine("Address Title (e.g., Home, Office): ");
        String recipient = io.readLine("Recipient Name: ");
        String phone = io.readLine("Phone Number: ");
        String country = io.readLine("Country: ");
        String city = io.readLine("City: ");
        String street = io.readLine("Street Address: ");
        String postal = io.readLine("Postal Code: ");
        boolean isDefault = io.readYesNo("Set as default address? (y/n): ");
        Address address = userService.addAddress(title, recipient, phone, country, city, street, postal, isDefault);
        io.println("Address added: " + address.formatAddress());
    }

    private void listAddresses() {
        List<Address> addresses = userService.getUserAddresses();
        if (addresses.isEmpty()) {
            io.println("No addresses registered.");
            return;
        }
        addresses.forEach(address -> io.println(address.formatAddress()));
    }

    private void updateAddress() {
        String addressId = io.readTrimmed("Address ID to update: ");
        String title = io.readLine("New Title: ");
        String recipient = io.readLine("New Recipient Name: ");
        String phone = io.readLine("New Phone Number: ");
        String country = io.readLine("New Country: ");
        String city = io.readLine("New City: ");
        String street = io.readLine("New Street Address: ");
        String postal = io.readLine("New Postal Code: ");
        boolean isDefault = io.readYesNo("Set as default address? (y/n): ");
        userService.updateAddress(addressId, title, recipient, phone, country, city, street, postal, isDefault);
        io.println("Address updated successfully.");
    }

    private void removeAddress() {
        String addressId = io.readTrimmed("Address ID to remove: ");
        userService.removeAddress(addressId);
        io.println("Address removed successfully.");
    }
}
