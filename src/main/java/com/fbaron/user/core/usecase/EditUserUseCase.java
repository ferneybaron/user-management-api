package com.fbaron.user.core.usecase;

import com.fbaron.user.core.exception.UserNotFoundException;
import com.fbaron.user.core.model.User;

import java.util.UUID;

/**
 * Inbound port (Driving Port) — defines the full update contract for a User.
 * Username is intentionally excluded from updates to preserve referential integrity.
 */
public interface EditUserUseCase {

    /**
     * Replaces the mutable fields of an existing user.
     *
     * @param id   primary key of the user to update
     * @param user to update;
     * @return the updated {@link User} domain object
     * @throws UserNotFoundException when no user exists with the given id
     */
    User edit(UUID id, User user);
}
