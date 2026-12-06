package com.davidskyspace.onionddd.application.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.davidskyspace.onionddd.domain.model.UserMapper;
import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;
import com.davidskyspace.onionddd.domain.repository.UserRepository;
import com.davidskyspace.onionddd.domain.service.UserDomainService;

/**
 * Application Service: process orchestration and DTO conversion only, no business
 * invariants (spec section 3.1). {@code createUser} delegates the "username already
 * taken" rule to {@link UserDomainService} rather than re-implementing it here — that
 * delegation is the whole point of splitting this class from the Domain Service.
 * Equivalent to the NestJS template's {@code application/services/user.services.ts}
 * ({@code UserService}).
 */
@Service
public class UserApplicationService {

    private final UserRepository userRepository;
    private final UserDomainService userDomainService;

    public UserApplicationService(UserRepository userRepository, UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
    }

    public UserResponseModel createUser(UserRequestModel request) {
        User newUser = UserMapper.toDomain(request);
        User saved = userDomainService.registerUser(newUser); // business rule delegated to the Domain Service
        return UserMapper.toResponse(saved);
    }

    public Optional<UserResponseModel> getUserById(Long id) {
        return userRepository.findById(id).map(UserMapper::toResponse);
    }

    public List<UserResponseModel> getAllUsers() {
        return userRepository.findAll().stream().map(UserMapper::toResponse).toList();
    }
}
