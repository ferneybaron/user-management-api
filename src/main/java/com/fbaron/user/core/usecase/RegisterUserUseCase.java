package com.fbaron.user.core.usecase;


import com.fbaron.user.core.model.User;

/**
 * Inbound port (Driving Port) — defines the user registration contract.
 * REST adapters depend on this interface; they never call the service directly.
 */
public interface RegisterUserUseCase {

    /**
     * Creates and persists a new user with a generated unique ID and timestamps.
     *
     * @param user the user to register;
     * @return the newly persisted {@link User} domain object including generated ID
     */
    User register(User user);
}
