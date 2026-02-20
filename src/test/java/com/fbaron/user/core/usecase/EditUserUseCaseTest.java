package com.fbaron.user.core.usecase;

import com.fbaron.user.core.exception.UserNotFoundException;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.model.UserRole;
import com.fbaron.user.core.repository.UserCommandRepository;
import com.fbaron.user.core.repository.UserQueryRepository;
import com.fbaron.user.core.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * Unit tests for {@link UserService#edit(UUID, User)}.
 * No Spring context — pure Mockito, proving the core is framework-agnostic.
 */
@ExtendWith(MockitoExtension.class)
class EditUserUseCaseTest {

    @Mock
    private UserQueryRepository userQueryRepository;

    @Mock
    private UserCommandRepository userCommandRepository;

    private UserService underTest;

    @BeforeEach
    void setUp() {
        underTest = new UserService(userQueryRepository, userCommandRepository);
    }

    private User buildUser(UUID id) {
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .id(id)
                .username("jdoe")
                .email("jdoe@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .active(true)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .build();
    }

    @Nested
    @DisplayName("edit()")
    class EditTests {

        @Test
        @DisplayName("should update user when user exists")
        void edit_success() {
            UUID userId = UUID.randomUUID();
            User existingUser = buildUser(userId);
            given(userQueryRepository.findById(userId)).willReturn(Optional.of(existingUser));

            User updatedData = User.builder()
                    .email("newemail@example.com")
                    .firstName("Jane")
                    .lastName("Smith")
                    .role(UserRole.ADMIN)
                    .active(false)
                    .build();

            User savedUser = buildUser(userId);
            savedUser.setEmail("newemail@example.com");
            savedUser.setFirstName("Jane");
            savedUser.setLastName("Smith");
            savedUser.setRole(UserRole.ADMIN);
            savedUser.setActive(false);
            given(userCommandRepository.save(any(User.class))).willReturn(savedUser);

            User result = underTest.edit(userId, updatedData);

            assertThat(result.getId()).isEqualTo(userId);
            assertThat(result.getEmail()).isEqualTo("newemail@example.com");
            assertThat(result.getFirstName()).isEqualTo("Jane");
            assertThat(result.getLastName()).isEqualTo("Smith");
            assertThat(result.getRole()).isEqualTo(UserRole.ADMIN);
            assertThat(result.isActive()).isFalse();
            then(userCommandRepository).should().save(any(User.class));
        }

        @Test
        @DisplayName("should throw UserNotFoundException when user does not exist")
        void edit_notFound_throws() {
            UUID userId = UUID.randomUUID();
            given(userQueryRepository.findById(userId)).willReturn(Optional.empty());

            User updatedData = buildUser(userId);

            assertThatThrownBy(() -> underTest.edit(userId, updatedData))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining(userId.toString());

            then(userCommandRepository).should(never()).save(any());
        }
    }
}
