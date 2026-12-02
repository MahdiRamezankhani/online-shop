package org.example.model;

import java.util.Objects;

public final class Address {
    private final String id;
    private final String title;
    private final String recipientName;
    private final String phoneNumber;
    private final String country;
    private final String city;
    private final String streetAddress;
    private final String postalCode;
    private final boolean defaultAddress;

    public Address(String id, String title, String recipientName, String phoneNumber,
                   String country, String city, String streetAddress, String postalCode,
                   boolean defaultAddress) {
        validate(id, title, recipientName, phoneNumber, country, city, streetAddress, postalCode);
        this.id = id.trim();
        this.title = title.trim();
        this.recipientName = recipientName.trim();
        this.phoneNumber = phoneNumber.trim();
        this.country = country.trim();
        this.city = city.trim();
        this.streetAddress = streetAddress.trim();
        this.postalCode = postalCode.trim();
        this.defaultAddress = defaultAddress;
    }

    private void validate(String id, String title, String recipientName, String phoneNumber,
                          String country, String city, String streetAddress, String postalCode) {
        if (isBlank(id) || isBlank(title) || isBlank(recipientName) || isBlank(phoneNumber)
                || isBlank(country) || isBlank(city) || isBlank(streetAddress) || isBlank(postalCode)) {
            throw new IllegalArgumentException("All address fields must be valid and non-empty.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public Address withDefault(boolean isDefault) {
        return new Address(id, title, recipientName, phoneNumber, country, city, streetAddress, postalCode, isDefault);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public String formatAddress() {
        return String.format("[%s] %s (Recipient: %s) - %s, %s, %s, PostalCode: %s, Phone: %s %s",
                id, title, recipientName, country, city, streetAddress, postalCode, phoneNumber,
                defaultAddress ? "[DEFAULT]" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address address)) return false;
        return Objects.equals(id, address.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
