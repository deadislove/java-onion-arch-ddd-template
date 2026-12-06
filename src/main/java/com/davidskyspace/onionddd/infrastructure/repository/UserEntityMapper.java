package com.davidskyspace.onionddd.infrastructure.repository;

import com.davidskyspace.onionddd.domain.model.entity.User;

/**
 * Hand-written domain &lt;-&gt; JPA entity mapper, the one class in {@code infrastructure}
 * allowed to see both {@link User} and {@link UserJpaEntity}.
 */
public class UserEntityMapper {

    public User toDomain(UserJpaEntity jpaEntity) {
        if (jpaEntity == null) {
            return null;
        }
        return new User(jpaEntity.getId(), jpaEntity.getUsername(), jpaEntity.getPassword(), jpaEntity.getEmail());
    }

    public UserJpaEntity toJpaEntity(User domain) {
        if (domain == null) {
            return null;
        }
        return new UserJpaEntity(domain.getId(), domain.getUsername(), domain.getPassword(), domain.getEmail());
    }
}
