package com.fbaron.user.core.repository;

import com.fbaron.user.core.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Outbound port (Driven Port) — read side of the CQRS split for User persistence.
 * The data module provides the concrete JPA implementation; the core knows nothing about JPA.
 */
public interface UserQueryRepository {

    /**
     * Retrieves all persisted users ordered by creation date descending.
     */
    List<User> findAll();

    /**
     * Looks up a user by its primary key.
     *
     * @param id the user's unique identifier
     * @return an {@link Optional} containing the user, or empty if not found
     */
    Optional<User> findById(UUID id);

    /**
     * Checks for username uniqueness before registration.
     *
     * @param username the candidate username
     * @return {@code true} if a user with the given username already exists
     */
    boolean existsByUsername(String username);

    /**
     * Checks for email uniqueness before registration or update.
     *
     * @param email the candidate email address
     * @return {@code true} if a user with the given email already exists
     */
    boolean existsByEmail(String email);

    /**
     * Checks email uniqueness while excluding the user being updated.
     * Prevents false positive collision when a user updates their own profile.
     */
    boolean existsByEmailAndIdNot(String email, UUID id);
}
