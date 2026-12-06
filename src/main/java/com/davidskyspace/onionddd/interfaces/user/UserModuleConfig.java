package com.davidskyspace.onionddd.interfaces.user;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.davidskyspace.onionddd.infrastructure.repository.UserEntityMapper;

/**
 * Spring has no {@code @Module} construct, so this is the one place the User domain's
 * wiring is written down explicitly. Component scanning already registers
 * {@link UserController} and friends as beans; this just wires the plain
 * {@link UserEntityMapper} collaborator that scanning wouldn't otherwise pick up.
 */
@Configuration
public class UserModuleConfig {

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }
}
