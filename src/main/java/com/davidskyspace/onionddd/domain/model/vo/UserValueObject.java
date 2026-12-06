package com.davidskyspace.onionddd.domain.model.vo;

/**
 * The constructor only accepts username/email/password — there's no setter and no way
 * to carry an {@code id} through this class, which is what whitelists the fields.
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
