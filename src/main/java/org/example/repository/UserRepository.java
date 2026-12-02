package org.example.repository;

import org.example.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction for {@link User} aggregates.
 */
public interface UserRepository {

    void save(User user);

    Optional<User> findById(String userId);

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    List<User> findAll();
}
