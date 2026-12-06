package com.davidskyspace.onionddd.domain.model.response;

/**
 * Controller output. Carries {@code id} (so {@code GET /api/users/{id}} is
 * addressable) and deliberately drops {@code password} — never echo credentials back
 * to a client.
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
