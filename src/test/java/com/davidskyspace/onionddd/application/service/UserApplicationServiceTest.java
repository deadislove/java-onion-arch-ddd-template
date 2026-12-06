package com.davidskyspace.onionddd.application.service;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;
import com.davidskyspace.onionddd.domain.repository.UserRepository;
import com.davidskyspace.onionddd.domain.service.UserDomainService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure JUnit 5 + Mockito test: no Spring context, mocking both
 * {@link UserRepository} and {@link UserDomainService}. Proves
 * {@link UserApplicationService} only orchestrates calls and maps DTOs — it delegates
 * the "username already taken" rule to {@link UserDomainService} rather than
 * re-checking it (spec section 6).
 */
@ExtendWith(MockitoExtension.class)
class UserApplicationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDomainService userDomainService;

    @Test
    void createUserDelegatesToDomainServiceAndMapsResponse() {
        UserApplicationService applicationService = new UserApplicationService(userRepository, userDomainService);
        UserRequestModel request = new UserRequestModel("carol", "secret", "carol@example.com");
        User saved = new User(1L, "carol", "secret", "carol@example.com");
        when(userDomainService.registerUser(any(User.class))).thenReturn(saved);

        UserResponseModel response = applicationService.createUser(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("carol");
        assertThat(response.getEmail()).isEqualTo("carol@example.com");
        verify(userDomainService).registerUser(any(User.class));
    }

    @Test
    void getUserByIdMapsEntityToResponse() {
        UserApplicationService applicationService = new UserApplicationService(userRepository, userDomainService);
        User entity = new User(2L, "dave", "secret", "dave@example.com");
        when(userRepository.findById(2L)).thenReturn(Optional.of(entity));

        Optional<UserResponseModel> response = applicationService.getUserById(2L);

        assertThat(response).isPresent();
        assertThat(response.get().getUsername()).isEqualTo("dave");
    }

    @Test
    void getUserByIdReturnsEmptyWhenMissing() {
        UserApplicationService applicationService = new UserApplicationService(userRepository, userDomainService);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<UserResponseModel> response = applicationService.getUserById(99L);

        assertThat(response).isEmpty();
    }

    @Test
    void getAllUsersMapsEveryEntity() {
        UserApplicationService applicationService = new UserApplicationService(userRepository, userDomainService);
        User a = new User(1L, "erin", "secret", "erin@example.com");
        User b = new User(2L, "frank", "secret", "frank@example.com");
        when(userRepository.findAll()).thenReturn(List.of(a, b));

        List<UserResponseModel> responses = applicationService.getAllUsers();

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(UserResponseModel::getUsername).containsExactly("erin", "frank");
    }
}
