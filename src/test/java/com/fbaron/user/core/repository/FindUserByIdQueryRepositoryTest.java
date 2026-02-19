package com.fbaron.user.core.repository;

import com.fbaron.user.core.config.PostgresIntegrationTestBase;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.model.UserRole;
import com.fbaron.user.data.jpa.UserJpaAdapter;
import com.fbaron.user.data.jpa.mapper.UserJpaMapperImpl;
import com.fbaron.user.data.jpa.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link UserJpaAdapter} using a test container database.
 * {@code @DataJpaTest} loads only JPA-relevant beans — no full Spring context.
 */
class FindUserByIdQueryRepositoryTest extends PostgresIntegrationTestBase {

    @Autowired
    private UserJpaRepository userJpaRepository;

    @Autowired
    private UserJpaMapperImpl userJpaMapper;


    private UserJpaAdapter underTest;

    @BeforeEach
    void setUp() {
        underTest = new UserJpaAdapter(userJpaRepository, userJpaMapper);
    }

    private User buildDomainModelUser(String username, String email) {
        var localDateNow = LocalDateTime.now();
        return User.builder()
                .username(username)
                .email(email)
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.USER)
                .createdAt(localDateNow)
                .updatedAt(localDateNow)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("should return empty when id does not exist")
    void findById_userNotFound_returnsEmpty() {
        Optional<User> result = underTest.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should return mapped domain model with all fields populated correctly")
    void findById_returnsMappedDomainModelCorrectly() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "john@example.com"));

        Optional<User> result = underTest.findById(saved.getId());

        assertThat(result).isPresent();
        User user = result.get();
        assertThat(user.getId()).isEqualTo(saved.getId());
        assertThat(user.getUsername()).isEqualTo("jdoe");
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
        assertThat(user.isActive()).isTrue();
    }

    @Test
    @DisplayName("should return inactive user — findById does not filter by active status")
    void findById_inactiveUser_stillReturnsUser() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "john@example.com"));
        saved.deactivate();
        underTest.save(saved);

        Optional<User> result = underTest.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().isActive()).isFalse();
    }

}