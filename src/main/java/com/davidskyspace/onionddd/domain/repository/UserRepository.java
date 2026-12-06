package com.davidskyspace.onionddd.domain.repository;

import java.util.List;
import java.util.Optional;

import com.davidskyspace.onionddd.domain.model.entity.User;

/**
 * Contract the {@code domain} and {@code application} layers depend on, implemented by
 * {@link com.davidskyspace.onionddd.infrastructure.repository.UserRepositoryImpl}.
 * Spring resolves it by type — any constructor parameter of this type gets the single
 * matching bean, no manual binding required.
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    /**
     * Looks for a user that would collide with {@code user} on the "username already
     * taken" invariant: same {@code username}, different {@code id} (or no id yet, on
     * registration).
     */
    Optional<User> findUser(User user);

    List<User> findAll();

    User save(User user);
}
