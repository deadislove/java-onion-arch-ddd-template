package com.davidskyspace.onionddd.domain.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure JUnit 5 + Mockito test: no Spring context, mocking only
 * {@link UserRepository}. Proves the "username already taken" invariant lives in the
 * Domain Service and holds regardless of delivery mechanism (spec section 6).
 */
@ExtendWith(MockitoExtension.class)
class UserDomainServiceTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void registersUserWhenUsernameIsFree() {
        UserDomainService domainService = new UserDomainService(userRepository);
        User candidate = new User(null, "alice", "secret", "alice@example.com");
        when(userRepository.findUser(candidate)).thenReturn(Optional.empty());
        User saved = new User(1L, "alice", "secret", "alice@example.com");
        when(userRepository.save(any(User.class))).thenReturn(saved);

        User result = domainService.registerUser(candidate);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("alice");
    }

    @Test
    void rejectsRegistrationWhenUsernameAlreadyTaken() {
        UserDomainService domainService = new UserDomainService(userRepository);
        User candidate = new User(null, "bob", "secret", "bob@example.com");
        when(userRepository.findUser(candidate))
                .thenReturn(Optional.of(new User(2L, "bob", "other", "bob2@example.com")));

        assertThatThrownBy(() -> domainService.registerUser(candidate))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already taken");

        verify(userRepository, never()).save(any(User.class));
    }
}
