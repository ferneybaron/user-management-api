package com.fbaron.user.core.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    private User buildActiveUser() {
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .id(1L)
                .username("jdoe")
                .email("john@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .build();
    }

    @Test
    @DisplayName("should set active to false when deactivated")
    void deactivate_setsActiveFalse() {
        User user = buildActiveUser();

        user.deactivate();

        assertThat(user.isActive()).isFalse();
    }

    @Test
    @DisplayName("should update updatedAt timestamp when deactivated")
    void deactivate_updatesTimestamp() {
        LocalDateTime before = LocalDateTime.now();
        User user = buildActiveUser();

        user.deactivate();

        assertThat(user.getUpdatedAt()).isAfterOrEqualTo(before);
    }

    @Test
    @DisplayName("should preserve all other fields when deactivated")
    void deactivate_doesNotMutateOtherFields() {
        User user = buildActiveUser();

        user.deactivate();

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getUsername()).isEqualTo("jdoe");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("should be idempotent — deactivating twice does not throw")
    void deactivate_twice_isIdempotent() {
        User user = buildActiveUser();

        user.deactivate();
        user.deactivate();

        assertThat(user.isActive()).isFalse();
    }

    @Test
    @DisplayName("should never modify createdAt when deactivated")
    void deactivate_neverMutatesCreatedAt() {
        LocalDateTime localDateNow = LocalDateTime.of(2024, 1, 15, 10, 0, 0);
        var user = User.builder()
                .id(1L)
                .username("jdoe")
                .email("john@example.com")
                .firstName("John")
                .firstName("Doe")
                .role(UserRole.USER)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .build();

        user.deactivate();

        assertThat(user.getCreatedAt()).isEqualTo(localDateNow);
    }
}