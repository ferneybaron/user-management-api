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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link UserJpaAdapter} using a test container database.
 * {@code @DataJpaTest} loads only JPA-relevant beans — no full Spring context.
 */
class FindAllUsersQueryRepositoryTest extends PostgresIntegrationTestBase {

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

}