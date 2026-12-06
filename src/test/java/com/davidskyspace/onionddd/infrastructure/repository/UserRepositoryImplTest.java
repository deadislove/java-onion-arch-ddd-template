package com.davidskyspace.onionddd.infrastructure.repository;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.davidskyspace.onionddd.domain.model.entity.User;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@code @DataJpaTest} boots only the JPA slice against embedded H2: no web layer, no
 * full {@code ApplicationContext}. This is the persistence-layer test tier (spec
 * section 6), proving {@link UserRepositoryImpl}'s JPA mapping/queries work.
 */
@DataJpaTest
class UserRepositoryImplTest {

    @Autowired
    private UserJpaRepository userJpaRepository;

    private UserRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new UserRepositoryImpl(userJpaRepository, new UserEntityMapper());
    }

    @Test
    void savesAndFindsUserById() {
        User saved = repository.save(new User(null, "gina", "secret", "gina@example.com"));

        Optional<User> found = repository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("gina");
    }

    @Test
    void findUserByUsernameDetectsCollisionOnRegistration() {
        repository.save(new User(null, "henry", "secret", "henry@example.com"));

        Optional<User> collision = repository.findUser(new User(null, "henry", "other", "henry2@example.com"));

        assertThat(collision).isPresent();
    }

    @Test
    void findUserExcludesOwnIdWhenChecking() {
        User saved = repository.save(new User(null, "irene", "secret", "irene@example.com"));

        Optional<User> collision = repository.findUser(
                new User(saved.getId(), "irene", "secret", "irene@example.com"));

        assertThat(collision).isEmpty();
    }

    @Test
    void findAllReturnsEverySavedUser() {
        repository.save(new User(null, "jack", "secret", "jack@example.com"));
        repository.save(new User(null, "kelly", "secret", "kelly@example.com"));

        assertThat(repository.findAll()).hasSizeGreaterThanOrEqualTo(2);
    }
}
