package com.davidskyspace.onionddd.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity, separate from {@link com.davidskyspace.onionddd.domain.model.entity.User}
 * so {@code jakarta.persistence.*} never leaks into the domain layer. Equivalent to the
 * NestJS template's {@code domain/Models/Entities/user.entity.ts} ({@code User}),
 * except there the TypeORM decorators sit directly on the domain entity; this is the
 * Java port's explicit fix for that coupling (spec section 3.3 / section 7). Table
 * name/columns match the demo schema in spec section 4. The table name is wrapped in
 * backticks so Hibernate quotes it per-dialect ({@code "user"} on H2/PostgreSQL,
 * {@code `user`} on MySQL): {@code user} is a reserved word in all three.
 */
@Entity
@Table(name = "`user`")
public class UserJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    public UserJpaEntity() {
    }

    public UserJpaEntity(Long id, String username, String password, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
