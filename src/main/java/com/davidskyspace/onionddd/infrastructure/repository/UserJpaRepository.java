package com.davidskyspace.onionddd.infrastructure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. Equivalent to the
 * NestJS template's TypeORM {@code Repository<User>} injected into
 * {@code infrastructure/Repositories/user.repo.ts}'s {@code UserRepository}. This is
 * not the domain-facing {@link com.davidskyspace.onionddd.domain.repository.UserRepository};
 * {@link UserRepositoryImpl} is the adapter bridging the two (spec section 3.2).
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    Optional<UserJpaEntity> findByUsername(String username);

    Optional<UserJpaEntity> findByUsernameAndIdNot(String username, Long id);
}
