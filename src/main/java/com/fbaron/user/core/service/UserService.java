package com.fbaron.user.core.service;

import com.fbaron.user.core.exception.UserAlreadyExistsException;
import com.fbaron.user.core.exception.UserNotFoundException;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.repository.UserCommandRepository;
import com.fbaron.user.core.repository.UserQueryRepository;
import com.fbaron.user.core.usecase.EditUserUseCase;
import com.fbaron.user.core.usecase.GetUserUseCase;
import com.fbaron.user.core.usecase.RegisterUserUseCase;
import com.fbaron.user.core.usecase.RemoveUserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class UserService implements RegisterUserUseCase, GetUserUseCase, EditUserUseCase, RemoveUserUseCase {

    private final UserQueryRepository userQueryRepository;
    private final UserCommandRepository userCommandRepository;

    @Override
    public User register(User user) {
        var username = user.getUsername();
        var email = user.getEmail();
        log.info("Registering new user with username={}", user.getUsername());

        if (userQueryRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("username", username);
        }
        if (userQueryRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("email", email);
        }

        user.activate();
        User saved = userCommandRepository.save(user);

        log.info("User registered successfully with id={}", saved.getId());
        return saved;
    }

    @Override
    public List<User> findAll() {
        log.info("Fetching all users");
        return userQueryRepository.findAll();
    }

    @Override
    public User findById(UUID id) {
        log.info("Fetching user by id={}", id);
        return userQueryRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public User edit(UUID userId, User user) {
        var email = user.getEmail();
        log.info("Updating user id={}", userId);

        User existing = userQueryRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (userQueryRepository.existsByEmailAndIdNot(email, userId)) {
            throw new UserAlreadyExistsException("email", email);
        }

        existing.applyUpdate(user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole(), user.isActive());
        User updated = userCommandRepository.save(existing);

        log.info("User id={} updated successfully", userId);
        return updated;
    }

    @Override
    public void removeById(UUID userId) {
        log.info("Deleting user id={}", userId);

        User existing = userQueryRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        existing.deactivate();
        User saved = userCommandRepository.save(existing);
        log.info("User id={} deleted successfully", userId);
    }
}
