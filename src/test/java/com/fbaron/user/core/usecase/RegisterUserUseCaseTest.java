package com.fbaron.user.core.usecase;

import com.fbaron.user.core.exception.UserAlreadyExistsException;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

/**
 * Unit tests for {@link UserService}.
 * No Spring context — pure Mockito, proving the core is framework-agnostic.
 */
@ExtendWith(MockitoExtension.class)
public class RegisterUserUseCaseTest {

    @Mock
    private UserQueryRepository userQueryRepository;

    @Mock
    private UserCommandRepository userCommandRepository;

    private UUID userId;

    private UserService underTest;

    @BeforeEach
    void setUp() {
        underTest = new UserService(userQueryRepository, userCommandRepository);
    }

    private User buildUser(Long id) {
        userId = UUID.fromString("6ce03eb6-b421-4254-8fd8-64cd24376b4f");
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .id(userId)
                .username("jdoe")
                .email("john@example.com")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .build();
    }

    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        @DisplayName("should register user when username and email are unique")
        void register_success() {
            given(userQueryRepository.existsByUsername("jdoe")).willReturn(false);
            given(userQueryRepository.existsByEmail("john@example.com")).willReturn(false);
            User saved = buildUser(1L);
            given(userCommandRepository.save(any(User.class))).willReturn(saved);

            var userToRegister = buildUser(null);

            User result = underTest.register(userToRegister);

            assertThat(result.getId()).isEqualTo(userId);
            assertThat(result.getUsername()).isEqualTo("jdoe");
            then(userCommandRepository).should().save(any(User.class));
        }

        @Test
        @DisplayName("should throw UserAlreadyExistsException when username is taken")
        void register_duplicateUsername_throws() {
            given(userQueryRepository.existsByUsername("jdoe")).willReturn(true);

            var userToRegister = buildUser(null);

            assertThatThrownBy(() ->
                    underTest.register(userToRegister))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessageContaining("username");

            then(userCommandRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("should throw UserAlreadyExistsException when email is taken")
        void register_duplicateEmail_throws() {
            given(userQueryRepository.existsByUsername("jdoe")).willReturn(false);
            given(userQueryRepository.existsByEmail("john@example.com")).willReturn(true);

            var userToRegister = buildUser(null);


            assertThatThrownBy(() ->
                    underTest.register(userToRegister))
                    .isInstanceOf(UserAlreadyExistsException.class)
                    .hasMessageContaining("email");

            then(userCommandRepository).should(never()).save(any());
        }
    }
}
