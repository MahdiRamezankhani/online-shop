package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;

/**
 * Enforces uniqueness of the e-mail address and phone number used as login identifiers.
 *
 * <p>Extracted from {@code AuthService} so that both registration and profile updates share one
 * policy without duplicating it (SRP).</p>
 */
public class UniqueIdentifierChecker {

    private final UserRepository userRepository;

    public UniqueIdentifierChecker(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void check(String email, String phone, String excludeUserId) {
        for (User existing : userRepository.findAll()) {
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
}
