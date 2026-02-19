package com.fbaron.user.core.exception;

/**
 * Thrown when a registration or update violates a unique constraint
 * (username or email already taken).
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String field, String value) {
        super("User already exists with " + field + ": " + value);
    }
}
