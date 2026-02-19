package com.fbaron.user.config;

import com.fbaron.user.core.repository.UserCommandRepository;
import com.fbaron.user.core.repository.UserQueryRepository;
import com.fbaron.user.core.service.UserService;
import com.fbaron.user.data.jpa.UserJpaAdapter;
import com.fbaron.user.data.jpa.mapper.UserJpaMapper;
import com.fbaron.user.data.jpa.repository.UserJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring {@code @Configuration} class that wires the hexagonal architecture together.
 *
 * <p>This is the <em>only</em> place where concrete classes are instantiated and
 * bound to their interfaces. The pattern here is the {@code Factory Method / DI} pattern:
 * Spring constructs the adapters and injects them into the service which is then
 * exposed as use-case beans consumed by the web layer.
 *
 * <p>Benefits of this explicit wiring approach:
 * <ul>
 *   <li>No annotation scanning magic — the dependency graph is readable at a glance.</li>
 *   <li>Easy to swap adapters in tests (use an in-memory implementation instead of JPA).</li>
 *   <li>Keeps the core completely Spring-free.</li>
 * </ul>
 */
@Configuration
public class UserBeanConfiguration {

    /**
     * Creates the core service and exposes it under all four use-case interface types.
     * The web module's adapters depend exclusively on these interface beans.
     */
    @Bean
    public UserService userService(UserQueryRepository userQueryRepository,
                                   UserCommandRepository userCommandRepository) {
        return new UserService(userQueryRepository, userCommandRepository);
    }

    /**
     * Creates the JPA-backed adapter that satisfies both repository ports.
     * Exposed as both {@link UserQueryRepository} and {@link UserCommandRepository}
     * via separate bean definitions below.
     */
    @Bean
    public UserJpaAdapter userJpaAdapter(UserJpaRepository userJpaRepository,
                                         UserJpaMapper userJpaMapper) {
        return new UserJpaAdapter(userJpaRepository, userJpaMapper);
    }
}
