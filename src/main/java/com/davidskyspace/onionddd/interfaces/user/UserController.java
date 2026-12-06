package com.davidskyspace.onionddd.interfaces.user;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.davidskyspace.onionddd.application.service.UserApplicationService;
import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;

/**
 * Lives directly under {@code interfaces/user}, matching the NestJS template's
 * placement of {@code user.controller.ts} next to {@code user.module.ts} under
 * {@code interfaces/user/} (spec section 2). Delegates every operation straight to
 * {@link UserApplicationService}; no business rule lives here.
 *
 * <p>The local {@link #handleUsernameTaken(IllegalStateException)} handler translates
 * the Domain Service's invariant violation into {@code 409 Conflict}. This is
 * intentionally a controller-local {@code @ExceptionHandler}, not a global
 * {@code @RestControllerAdvice}: a unified response envelope + global exception
 * handler is still an open backlog item (spec section 8), same gap the original
 * NestJS template leaves open.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserApplicationService userApplicationService;

    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseModel createUser(@Valid @RequestBody UserRequestModel request) {
        return userApplicationService.createUser(request);
    }

    @GetMapping("/{id}")
    public UserResponseModel getUserById(@PathVariable Long id) {
        return userApplicationService.getUserById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    @GetMapping
    public List<UserResponseModel> getAllUsers() {
        return userApplicationService.getAllUsers();
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleUsernameTaken(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
