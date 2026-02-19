package com.fbaron.user.data.jpa;

import com.fbaron.user.config.UserBeanConfiguration;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.repository.UserCommandRepository;
import com.fbaron.user.core.repository.UserQueryRepository;
import com.fbaron.user.data.jpa.entity.UserJpaEntity;
import com.fbaron.user.data.jpa.mapper.UserJpaMapper;
import com.fbaron.user.data.jpa.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Driven adapter — implements both outbound repository ports using Spring Data JPA.
 *
 * <p>Note: The {@code @Repository} stereotype is intentionally absent.
 * Bean registration is handled declaratively in {@link UserBeanConfiguration}
 * to keep the data module's Spring wiring explicit and centralized.
 */
@Slf4j
@RequiredArgsConstructor
public class UserJpaAdapter implements UserQueryRepository, UserCommandRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserJpaMapper userJpaMapper;

    @Override
    public List<User> findAll() {
        return userJpaRepository.findAllByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(userJpaMapper::toModel)
                .toList();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaRepository.findById(id)
                .map(userJpaMapper::toModel);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByEmailAndIdNot(String email, UUID id) {
        return userJpaRepository.existsByEmailAndIdNot(email, id);
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = userJpaMapper.toEntity(user);
        UserJpaEntity saved = userJpaRepository.save(entity);
        log.debug("Persisted user entity with id={}", saved.getId());
        return userJpaMapper.toModel(saved);
    }
}
