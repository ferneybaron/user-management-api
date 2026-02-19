package com.fbaron.user.core.usecase;


import com.fbaron.user.core.exception.UserNotFoundException;
import com.fbaron.user.core.model.User;

import java.util.List;
import java.util.UUID;

/**
 * Inbound port (Driving Port) — defines read operations for User management.
 */
public interface GetUserUseCase {

    /**
     * Returns all users currently stored in the system.
     * @return unmodifiable list of {@link User} domain objects
     */
    List<User> findAll();

    /**
     * Returns a single user by its unique identifier.
     *
     * @param id the user's primary key
     * @return the matching {@link User}
     * @throws UserNotFoundException when no user exists with the given id
     */
    User findById(UUID id);
}
