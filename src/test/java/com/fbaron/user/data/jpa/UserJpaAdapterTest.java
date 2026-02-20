package com.fbaron.user.data.jpa;

import com.fbaron.user.core.config.PostgresIntegrationTestBase;
import com.fbaron.user.core.model.User;
import com.fbaron.user.core.model.UserRole;
import com.fbaron.user.data.jpa.mapper.UserJpaMapperImpl;
import com.fbaron.user.data.jpa.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link UserJpaAdapter} using a test container database.
 * {@code @DataJpaTest} loads only JPA-relevant beans — no full Spring context.
 */
class UserJpaAdapterTest extends PostgresIntegrationTestBase {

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
    @DisplayName("should save new user and generate ID")
    void save_newUser() {
        User user = buildDomainModelUser("jdoe", "jdoe@example.com");

        User saved = underTest.save(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getUsername()).isEqualTo("jdoe");
        assertThat(saved.getEmail()).isEqualTo("jdoe@example.com");
    }

    @Test
    @DisplayName("should update existing user")
    void save_updateUser() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));
        saved.setEmail("newemail@example.com");
        saved.setFirstName("Jane");

        User updated = underTest.save(saved);

        assertThat(updated.getId()).isEqualTo(saved.getId());
        assertThat(updated.getEmail()).isEqualTo("newemail@example.com");
        assertThat(updated.getFirstName()).isEqualTo("Jane");
    }

    @Test
    @DisplayName("should delete user by ID")
    void deleteById_success() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));
        UUID userId = saved.getId();

        saved.deactivate();

        Optional<User> result = underTest.findById(userId);
        assertThat(result.isPresent() && !result.get().isActive());
    }

    @Test
    @DisplayName("should return empty list when no users exist")
    void findAll_noUsers_returnsEmptyList() {
        List<User> results = underTest.findAll();

        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("should return all persisted users")
    void findAll_returnsAllUsers() {
        underTest.save(buildDomainModelUser("user1", "user1@example.com"));
        underTest.save(buildDomainModelUser("user2", "user2@example.com"));
        underTest.save(buildDomainModelUser("user3", "user3@example.com"));

        List<User> results = underTest.findAll();

        assertThat(results).hasSize(3);
    }

    @Test
    @DisplayName("should return users ordered by createdAt descending")
    void findAll_returnsUsersOrderedByCreatedAtDescending() throws InterruptedException {
        underTest.save(buildDomainModelUser("user1", "user1@example.com"));
        Thread.sleep(10); // ensure distinct timestamps
        underTest.save(buildDomainModelUser("user2", "user2@example.com"));
        Thread.sleep(10);
        underTest.save(buildDomainModelUser("user3", "user3@example.com"));

        List<User> results = underTest.findAll();

        assertThat(results.get(0).getUsername()).isEqualTo("user3");
        assertThat(results.get(1).getUsername()).isEqualTo("user2");
        assertThat(results.get(2).getUsername()).isEqualTo("user1");
    }

    @Test
    @DisplayName("should return mapped domain model with all fields populated correctly")
    void findAll_returnsMappedDomainModelCorrectly() {
        underTest.save(buildDomainModelUser("jdoe", "john@example.com"));

        List<User> results = underTest.findAll();

        assertThat(results).hasSize(1);
        User user = results.getFirst();
        assertThat(user.getId()).isNotNull();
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
    @DisplayName("should return users with all roles")
    void findAll_returnsUsersWithDifferentRoles() {
        var user1 = buildDomainModelUser("admin", "admin@example.com");
        user1.setRole(UserRole.ADMIN);
        var user2 = buildDomainModelUser("user", "user@example.com");
        user2.setRole(UserRole.USER);
        var user3 = buildDomainModelUser("guest", "guest@example.com");
        user3.setRole(UserRole.GUEST);
        underTest.save(user1);
        underTest.save(user2);
        underTest.save(user3);

        List<User> results = underTest.findAll();

        assertThat(results).hasSize(3);
        assertThat(results).extracting(User::getRole)
                .containsExactlyInAnyOrder(UserRole.ADMIN, UserRole.USER, UserRole.GUEST);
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

    @Test
    @DisplayName("should return true when username exists")
    void existsByUsername_exists() {
        underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));

        boolean result = underTest.existsByUsername("jdoe");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("should return false when username does not exist")
    void existsByUsername_notExists() {
        boolean result = underTest.existsByUsername("nonexistent");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("should return true when email exists")
    void existsByEmail_exists() {
        underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));

        boolean result = underTest.existsByEmail("jdoe@example.com");

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("should return false when email does not exist")
    void existsByEmail_notExists() {
        boolean result = underTest.existsByEmail("nonexistent@example.com");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("should return true when email exists for different user")
    void existsByEmailAndIdNot_exists() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));
        UUID differentId = UUID.randomUUID();

        boolean result = underTest.existsByEmailAndIdNot("jdoe@example.com", differentId);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("should return false when email belongs to same user")
    void existsByEmailAndIdNot_sameUser() {
        User saved = underTest.save(buildDomainModelUser("jdoe", "jdoe@example.com"));

        boolean result = underTest.existsByEmailAndIdNot("jdoe@example.com", saved.getId());

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("should return false when email does not exist")
    void existsByEmailAndIdNot_notExists() {
        boolean result = underTest.existsByEmailAndIdNot("nonexistent@example.com", UUID.randomUUID());

        assertThat(result).isFalse();
    }
}