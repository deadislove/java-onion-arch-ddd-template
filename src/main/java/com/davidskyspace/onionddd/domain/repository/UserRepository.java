package com.davidskyspace.onionddd.domain.repository;

import java.util.List;
import java.util.Optional;

import com.davidskyspace.onionddd.domain.model.entity.User;

/**
 * Repository interface the {@code domain} and {@code application} layers depend on,
 * equivalent to the NestJS template's {@code domain/Interfaces/user.repo.interface.ts}
 * ({@code IUserRepository}). Implemented by
 * {@link com.davidskyspace.onionddd.infrastructure.repository.UserRepositoryImpl} (spec
 * section 3.2).
 *
 * <p>The NestJS version needs a manual DI token ({@code user_interface}, a plain string)
 * bound in {@code UserModule} via {@code { provide: user_interface, useClass: UserRepo }}.
 * Spring resolves this interface by type instead: both
 * {@link com.davidskyspace.onionddd.domain.service.UserDomainService} and
 * {@link com.davidskyspace.onionddd.application.service.UserApplicationService} simply
 * declare a {@code UserRepository} constructor parameter, and Spring injects the single
 * {@code UserRepositoryImpl} bean that satisfies it — no token binding step needed.
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    /**
     * Looks for a user that would collide with {@code user} on the "username already
     * taken" invariant: same {@code username}, different {@code id} (or no id yet, on
     * registration). Equivalent to {@code IUserRepository.findUser(user)} in the NestJS
     * template.
     */
    Optional<User> findUser(User user);

    List<User> findAll();

    User save(User user);
}
