package com.fbaron.user.core.usecase;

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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Unit tests for {@link UserService#findAll()}.
 * No Spring context — pure Mockito, proving the core is framework-agnostic.
 */
@ExtendWith(MockitoExtension.class)
class FindAllUsersUseCaseTest {

    @Mock
    private UserQueryRepository userQueryRepository;

    @Mock
    private UserCommandRepository userCommandRepository;

    private UserService underTest;

    @BeforeEach
    void setUp() {
        underTest = new UserService(userQueryRepository, userCommandRepository);
    }

    private User buildUser(String username, String email) {
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email(email)
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .active(true)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .build();
    }

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("should return all users when users exist")
        void findAll_success() {
            var user1 = buildUser("jdoe", "jdoe@example.com");
            var user2 = buildUser("asmith", "asmith@example.com");
            given(userQueryRepository.findAll()).willReturn(List.of(user1, user2));

            List<User> result = underTest.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).containsExactly(user1, user2);
            then(userQueryRepository).should().findAll();
        }

        @Test
        @DisplayName("should return empty list when no users exist")
        void findAll_emptyList() {
            given(userQueryRepository.findAll()).willReturn(List.of());

            List<User> result = underTest.findAll();

            assertThat(result).isEmpty();
            then(userQueryRepository).should().findAll();
        }
    }
}
