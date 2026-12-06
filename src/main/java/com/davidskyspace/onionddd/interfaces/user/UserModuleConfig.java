package com.davidskyspace.onionddd.interfaces.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.davidskyspace.onionddd.infrastructure.repository.UserEntityMapper;

/**
 * Stands in for the NestJS template's {@code interfaces/user/user.module.ts}
 * ({@code UserModule}). Spring has no {@code @Module} construct with explicit
 * {@code providers}/{@code imports}, so this is the one place the User domain's
 * boundary is written down explicitly. It doesn't re-declare
 * {@link UserController}, {@code UserApplicationService}, or {@code UserDomainService}
 * as beans — component scanning already does that via
 * {@code @RestController}/{@code @Service}/{@code @Component} — but it does wire the
 * plain {@link UserEntityMapper} collaborator that scanning wouldn't otherwise pick up
 * on its own (spec section 2).
 */
@Configuration
public class UserModuleConfig {

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }
}
