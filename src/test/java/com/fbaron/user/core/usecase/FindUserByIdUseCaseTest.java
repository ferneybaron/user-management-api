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
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Unit tests for {@link UserService#findById(UUID)}.
 * No Spring context — pure Mockito, proving the core is framework-agnostic.
 */
@ExtendWith(MockitoExtension.class)
class FindUserByIdUseCaseTest {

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
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("should return user when user exists")
        void findById_success() {
            UUID userId = UUID.randomUUID();
            User user = buildUser(userId);
            given(userQueryRepository.findById(userId)).willReturn(Optional.of(user));

            User result = underTest.findById(userId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(userId);
            assertThat(result.getUsername()).isEqualTo("jdoe");
            then(userQueryRepository).should().findById(userId);
        }

        @Test
        @DisplayName("should throw UserNotFoundException when user does not exist")
        void findById_notFound_throws() {
            UUID userId = UUID.randomUUID();
            given(userQueryRepository.findById(userId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.findById(userId))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining(userId.toString());

            then(userQueryRepository).should().findById(userId);
        }
    }
}
