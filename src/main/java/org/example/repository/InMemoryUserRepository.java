package org.example.repository;

import org.example.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory {@link UserRepository} implementation used by the console application.
 */
public final class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersById = new LinkedHashMap<>();

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "User cannot be null.");
        usersById.put(user.getId(), user);
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return usersById.values().stream()
                .filter(user -> email.equalsIgnoreCase(user.getEmail()))
                .findFirst();
    }

    @Override
    public Optional<User> findByPhone(String phone) {
        if (phone == null) {
            return Optional.empty();
        }
        return usersById.values().stream()
                .filter(user -> phone.equals(user.getPhone()))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(usersById.values());
    }
}
