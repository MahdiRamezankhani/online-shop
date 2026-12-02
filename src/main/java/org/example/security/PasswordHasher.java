package org.example.security;

/**
 * Hashes raw passwords before they reach the domain model.
 *
 * <p>Keeping hashing behind an interface isolates the algorithm choice from the authentication
 * workflow (DIP) and makes the authentication service testable with a fake hasher.</p>
 */
public interface PasswordHasher {

    String hash(String rawPassword);
}
