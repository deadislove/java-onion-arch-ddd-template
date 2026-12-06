package com.davidskyspace.onionddd.infrastructure.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA technical repository, auto-implemented at runtime. Not the
 * domain-facing {@link com.davidskyspace.onionddd.domain.repository.UserRepository} —
 * {@link UserRepositoryImpl} is the adapter bridging the two.
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

    Optional<UserJpaEntity> findByUsername(String username);

    Optional<UserJpaEntity> findByUsernameAndIdNot(String username, Long id);
}
