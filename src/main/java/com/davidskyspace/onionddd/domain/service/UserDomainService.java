package com.davidskyspace.onionddd.domain.service;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.repository.UserRepository;

/**
 * Domain Service: holds only invariants that stay true regardless of delivery
 * mechanism (REST today, a CLI or scheduled job tomorrow) — spec section 3.1's test
 * for what belongs here versus in
 * {@link com.davidskyspace.onionddd.application.service.UserApplicationService}.
 * "A username can't be registered twice" is exactly that kind of rule, which is why it
 * lives here and not in the Application Service's {@code createUser} orchestration.
 *
 * <p>This Domain Service / Application Service split is this template's defining trait
 * among the five Java templates in this family: {@code java-clean-arch-template} has
 * only a flat use-case layer, and {@code java-hex-arch-template} /
 * {@code java-modular-monolith-template} have only a single {@code @Service} per
 * domain (spec section 7). Equivalent to the NestJS template's
 * {@code domain/services/userDomain.service.ts} ({@code UserDomainServices.RegisterUser}).
 */
@Component
public class UserDomainService {

    private final UserRepository userRepository;

    public UserDomainService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        Optional<User> existingUser = userRepository.findUser(user);
        if (existingUser.isPresent()) {
            throw new IllegalStateException("User name already taken.");
        }
        User newUser = new User();
        newUser.setUsername(user.getUsername());
        newUser.setEmail(user.getEmail());
        newUser.setPassword(user.getPassword());
        return userRepository.save(newUser);
    }
}
