package com.davidskyspace.onionddd.domain.service;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.repository.UserRepository;

/**
 * Holds only invariants that stay true no matter the delivery mechanism — REST today,
 * a CLI or scheduled job tomorrow. "A username can't be registered twice" is that kind
 * of rule, which is why it lives here rather than in
 * {@link com.davidskyspace.onionddd.application.service.UserApplicationService}'s
 * orchestration.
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
