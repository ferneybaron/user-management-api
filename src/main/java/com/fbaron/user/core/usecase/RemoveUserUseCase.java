package com.fbaron.user.core.usecase;

import com.fbaron.user.core.exception.UserNotFoundException;

import java.util.UUID;

/**
 * Inbound port (Driving Port) — defines the deletion contract for a User.
 * Deletion is implemented as a soft delete; set {@code active = false}
 */
public interface RemoveUserUseCase {

    /**
     * Soft delete a user in the system.
     *
     * @param id primary key of the user to delete
     * @throws UserNotFoundException when no user exists with the given id
     */
    void removeById(UUID id);
}
