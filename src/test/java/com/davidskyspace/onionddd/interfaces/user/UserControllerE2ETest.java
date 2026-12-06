package com.davidskyspace.onionddd.interfaces.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.davidskyspace.onionddd.domain.model.request.UserRequestModel;
import com.davidskyspace.onionddd.domain.model.response.UserResponseModel;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full Spring context + real HTTP round trip over a random port (spec section 6),
 * equivalent to the NestJS template's {@code test/app.e2e-spec.ts}: controller ->
 * {@code UserApplicationService} -> {@code UserDomainService} -> {@code UserRepositoryImpl}
 * -> H2.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class UserControllerE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsAndFetchesUser() {
        UserRequestModel request = new UserRequestModel("liam", "secret", "liam@example.com");

        ResponseEntity<UserResponseModel> createResponse = restTemplate.postForEntity(
                "/api/users", request, UserResponseModel.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).isNotNull();
        Long id = createResponse.getBody().getId();

        ResponseEntity<UserResponseModel> getResponse = restTemplate.getForEntity(
                "/api/users/" + id, UserResponseModel.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().getUsername()).isEqualTo("liam");
    }

    @Test
    void rejectsDuplicateUsernameWithConflict() {
        UserRequestModel request = new UserRequestModel("mona", "secret", "mona@example.com");
        restTemplate.postForEntity("/api/users", request, UserResponseModel.class);

        UserRequestModel duplicate = new UserRequestModel("mona", "other", "mona2@example.com");
        ResponseEntity<String> response = restTemplate.postForEntity("/api/users", duplicate, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void returnsNotFoundForMissingUser() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/users/999999", HttpMethod.GET, HttpEntity.EMPTY, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
