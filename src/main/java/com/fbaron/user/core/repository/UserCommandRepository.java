package com.fbaron.user.core.repository;


import com.fbaron.user.core.model.User;

/**
 * Outbound port (Driven Port) — write side of the CQRS split for User persistence.
 * Separating commands from queries allows independent optimization and scaling strategies.
 */
public interface UserCommandRepository {

    /**
     * Persists a new or updated user and returns the saved state (including generated ID).
     * Handles both creation and updates, including soft-delete (active=false).
     *
     * @param user domain model to persist
     * @return the saved {@link User} with its generated primary key populated
     */
    User save(User user);
}
