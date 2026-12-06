package com.davidskyspace.onionddd.domain.model.vo;

/**
 * Value Object, equivalent to the NestJS template's {@code domain/Models/DTO/user.dto.ts}
 * ({@code UserValueObject}), which uses {@code class-transformer}'s
 * {@code @Exclude()}/{@code @Expose()} plus {@code excludeExtraneousValues: true} to
 * whitelist exactly {@code username}/{@code email}/{@code password} off of whatever's
 * passed in, deliberately dropping {@code id}. Java has no attribute-driven
 * {@code plainToInstance} equivalent, so the whitelist is enforced the idiomatic way
 * instead: a constructor that only accepts the three fields that belong on this VO,
 * with no setter for {@code id} anywhere on this class (spec section 3.3).
 */
public final class UserValueObject {

    private final String username;
    private final String email;
    private final String password;

    public UserValueObject(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
