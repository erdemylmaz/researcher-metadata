package com.researchecosystems.researchermetadata.controller.user;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.ErrorDto;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetUserTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private TokenService tokenService;

    @Test
    public void given_AdminToken_when_GetOwnUser_then_StatusCodeIs200() {
        // Given
        String email = "admin001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + user.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(user.getId(), userResponse.getId());
        assertEquals(user.getEmail(), userResponse.getEmail());
        assertEquals(user.getRole(), userResponse.getRole());
        assertEquals(UserRole.ADMIN, user.getRole());
    }

    @Test
    public void given_AdminToken_when_GetOtherUser_then_StatusCodeIs200() {
        // Given
        String email = "admin001@researcher.com";
        String otherEmail = "job_applicant001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        User otherUser = userRepository
                .findByEmail(otherEmail)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + otherUser.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(otherUser.getId(), userResponse.getId());
        assertEquals(otherUser.getEmail(), userResponse.getEmail());
        assertEquals(UserRole.JOB_APPLICANT, userResponse.getRole());
        assertEquals(UserRole.ADMIN, user.getRole());
    }

    @Test
    public void given_EditorToken_when_GetOwnUser_then_StatusCodeIs200() {
        // Given
        String email = "editor001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + user.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(user.getId(), userResponse.getId());
        assertEquals(user.getEmail(), userResponse.getEmail());
        assertEquals(user.getRole(), userResponse.getRole());
        assertEquals(UserRole.EDITOR, user.getRole());
    }

    @Test
    public void given_EditorToken_when_GetResearcherUser_then_StatusCodeIs200() {
        // Given
        String email = "editor001@researcher.com";
        String otherEmail = "researcher001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        User otherUser = userRepository
                .findByEmail(otherEmail)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + otherUser.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(otherUser.getId(), userResponse.getId());
        assertEquals(otherUser.getEmail(), userResponse.getEmail());
        assertEquals(UserRole.RESEARCHER, userResponse.getRole());
        assertEquals(UserRole.EDITOR, user.getRole());
    }

    @Test
    public void given_EditorToken_when_GetNonResearcherUser_then_StatusCodeIs401() {
        // Given
        String email = "editor001@researcher.com";
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        for (UserRole role : UserRole.values()) {
            if (role.equals(UserRole.RESEARCHER)
                    || role.equals(UserRole.EDITOR)) {
                continue;
            }

            String otherEmail = String.format(
                    "%s001@researcher.com",
                    role.name().toLowerCase()
            );
            User otherUser = userRepository
                    .findByEmail(otherEmail)
                    .orElseThrow(
                            () -> new RuntimeException("Invalid Test Data Provided")
                    );

            String userToken = tokenService.getTokenFor(user);

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<UserResponse> response = restTemplate.exchange(
                    baseUrl + "/user/" + otherUser.getId(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<UserResponse>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        }
    }

    @Test
    public void given_HRToken_when_GetOwnUser_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + user.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(user.getId(), userResponse.getId());
        assertEquals(user.getEmail(), userResponse.getEmail());
        assertEquals(user.getRole(), userResponse.getRole());
        assertEquals(UserRole.HR_SPECIALIST, user.getRole());
    }

    @Test
    public void given_HRToken_when_GetJobApplicantUser_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";
        String otherEmail = "job_applicant001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        User otherUser = userRepository
                .findByEmail(otherEmail)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + otherUser.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(otherUser.getId(), userResponse.getId());
        assertEquals(otherUser.getEmail(), userResponse.getEmail());
        assertEquals(UserRole.JOB_APPLICANT, userResponse.getRole());
        assertEquals(UserRole.HR_SPECIALIST, user.getRole());
    }

    @Test
    public void given_HRToken_when_GetNonJobApplicantUser_then_StatusCodeIs401() {
        // Given
        String email = "hr_specialist001@researcher.com";
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        for (UserRole role : UserRole.values()) {
            if (role.equals(UserRole.JOB_APPLICANT)
                    || role.equals(UserRole.HR_SPECIALIST)) {
                continue;
            }

            String otherEmail = String.format(
                    "%s001@researcher.com",
                    role.name().toLowerCase()
            );
            User otherUser = userRepository
                    .findByEmail(otherEmail)
                    .orElseThrow(
                            () -> new RuntimeException("Invalid Test Data Provided")
                    );

            String userToken = tokenService.getTokenFor(user);

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<UserResponse> response = restTemplate.exchange(
                    baseUrl + "/user/" + otherUser.getId(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<UserResponse>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        }
    }

    @Test
    public void given_UserToken_when_GetOwnUser_then_StatusCodeIs200() {
        // Given
        String email = "researcher001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + user.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(user.getId(), userResponse.getId());
        assertEquals(user.getEmail(), userResponse.getEmail());
        assertEquals(user.getRole(), userResponse.getRole());
    }

    @Test
    public void given_NoToken_when_GetOwnUser_then_StatusCodeIs401() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<UserResponse> response = restTemplate.exchange(
                baseUrl + "/user/" + user.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<UserResponse>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    public void given_NoToken_when_GetNonExistentUser_then_StatusCodeIs403() {
        // Given
        String userId = "invalid_id";

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                baseUrl + "/user/" + userId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<ErrorDto>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
