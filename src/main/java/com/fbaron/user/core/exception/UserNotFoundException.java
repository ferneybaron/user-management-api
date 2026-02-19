package com.fbaron.user.core.exception;

import java.util.UUID;

/**
 * Thrown when a requested user cannot be located in the system.
 * Unchecked to avoid polluting use-case signatures with infrastructure noise.
 */
public class UserNotFoundException extends RuntimeException {

    private final UUID userId;

    public UserNotFoundException(UUID userId) {
        super("User not found with id: " + userId);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
