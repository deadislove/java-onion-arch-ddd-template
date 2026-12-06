package com.davidskyspace.onionddd.domain.model.entity;

/**
 * Pure business Entity: plain POJO, no {@code jakarta.persistence.*} annotations.
 * Equivalent to the NestJS template's {@code domain/Models/Entities/user.entity.ts},
 * except there the TypeORM {@code @Entity}/{@code @Column} decorators sit directly on
 * this class (domain coupled to ORM). The Java port fixes that: persistence concerns
 * live only in {@link com.davidskyspace.onionddd.infrastructure.repository.UserJpaEntity}
 * (spec section 3.3 / section 7).
 */
public class User {

    private Long id;
    private String username;
    private String password;
    private String email;

    public User() {
    }

    public User(Long id, String username, String password, String email) {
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
