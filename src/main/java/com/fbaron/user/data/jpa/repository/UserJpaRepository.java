package com.fbaron.user.data.jpa.repository;

import com.fbaron.user.data.jpa.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link UserJpaEntity}.
 * This interface is an implementation detail of the data module;
 * it is never exposed to the core or web modules.
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    List<UserJpaEntity> findAllByActiveTrueOrderByCreatedAtDesc();
}
