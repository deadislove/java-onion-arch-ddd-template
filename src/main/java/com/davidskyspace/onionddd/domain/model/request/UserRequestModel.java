package com.davidskyspace.onionddd.domain.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Controller input. Equivalent to the NestJS template's
 * {@code domain/Models/reqeust/user.request.ts} ({@code UserRequestModel}); the Java
 * package name fixes the original's {@code reqeust} typo (spec section 2).
 */
public class UserRequestModel {

    @NotBlank(message = "username must not be blank")
    private String username;

    @NotBlank(message = "password must not be blank")
    private String password;

    @NotBlank(message = "email must not be blank")
    @Email(message = "email must be a well-formed email address")
    private String email;

    public UserRequestModel() {
    }

    public UserRequestModel(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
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
