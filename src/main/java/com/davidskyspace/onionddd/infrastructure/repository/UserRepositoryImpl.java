package com.davidskyspace.onionddd.infrastructure.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.repository.UserRepository;

/**
 * Implements {@link UserRepository} on top of Spring Data JPA, equivalent to the
 * NestJS template's {@code infrastructure/Repositories/user.repo.ts}
 * ({@code UserRepository implements IUserRepository}). Spring injects this wherever
 * {@code UserRepository} is requested by type (spec section 3.2); unlike the NestJS
 * version, no {@code user_interface} DI token string needs to be bound anywhere.
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    public UserRepositoryImpl(UserJpaRepository jpaRepository, UserEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findUser(User user) {
        if (user.getId() != null) {
            return jpaRepository.findByUsernameAndIdNot(user.getUsername(), user.getId()).map(mapper::toDomain);
        }
        return jpaRepository.findByUsername(user.getUsername()).map(mapper::toDomain);
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public User save(User user) {
        UserJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(user));
        return mapper.toDomain(saved);
    }
}
