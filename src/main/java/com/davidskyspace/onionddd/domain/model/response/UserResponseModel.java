package com.davidskyspace.onionddd.domain.model.response;

/**
 * Controller output. Equivalent to the NestJS template's
 * {@code domain/Models/response/user.response.ts} ({@code UserResponseModel}).
 *
 * <p>Deliberate deviation from the NestJS reference: the original's response model
 * carries {@code username}/{@code password}/{@code email} and omits {@code id}; this
 * port includes {@code id} (callers need it to address {@code GET /api/users/{id}})
 * and drops {@code password} (never echo credentials back to a client, demo template
 * or not). Field selection is still the Response Model's job, same as the reference.
 */
public class UserResponseModel {

    private Long id;
    private String username;
    private String email;

    public UserResponseModel() {
    }

    public UserResponseModel(Long id, String username, String email) {
        this.id = id;
        this.username = username;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
