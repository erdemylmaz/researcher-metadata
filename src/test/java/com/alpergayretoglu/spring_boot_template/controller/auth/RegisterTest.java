package com.alpergayretoglu.spring_boot_template.controller.auth;

import com.alpergayretoglu.spring_boot_template.BaseIntegrationTest;
import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.model.enums.UserRole;
import com.alpergayretoglu.spring_boot_template.model.request.RegisterRequest;
import com.alpergayretoglu.spring_boot_template.model.response.RegisterResponse;
import com.alpergayretoglu.spring_boot_template.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.profiles.active=test")
@ExtendWith(SpringExtension.class)
public class RegisterTest extends BaseIntegrationTest {
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void given_NoToken_when_Register_then_StatusCodeIs200() {
        // Given
        RegisterRequest registerRequest = new RegisterRequest(
                "user_not_exists@test.com",
                "pwd"
        );

        // When
        final HttpEntity<RegisterRequest> request = new HttpEntity<>(registerRequest);
        final ResponseEntity<RegisterResponse> response = restTemplate.exchange(
                baseUrl + "/auth/register",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<RegisterResponse>() {}
        );

        // Then
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());

        RegisterResponse registerResponse = response.getBody();
        Assertions.assertNotNull(registerResponse);

        User registeredUser = userRepository
                .findById(registerResponse.getId())
                .orElseThrow(
                        () -> new RuntimeException("User with given id not found for new registered user.")
                );

        Assertions.assertNotNull(registeredUser);
        Assertions.assertEquals(registerRequest.getEmail(), registeredUser.getEmail());
        Assertions.assertEquals(passwordEncoder.encode(registerRequest.getPassword()), registeredUser.getPasswordEncoded());
        Assertions.assertEquals(registerResponse.getId(), registeredUser.getId());
        Assertions.assertEquals(UserRole.JOB_APPLICANT, registeredUser.getRole());
    }

    @Test
    public void given_NoToken_when_RegisterWithExistingEmail_then_StatusCodeIs422() {
        // Given
        RegisterRequest registerRequest = new RegisterRequest(
                "hr001@researcher.com",
                "pwd"
        );

        // When
        final HttpEntity<RegisterRequest> request = new HttpEntity<>(registerRequest);
        final ResponseEntity<RegisterResponse> response = restTemplate.exchange(
                baseUrl + "/auth/register",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<RegisterResponse>() {}
        );

        // Then
        Assertions.assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    @Test
    public void given_NoToken_when_RegisterWithInvalidEmail_then_StatusCodeIs400() {
        // Given
        RegisterRequest registerRequest = new RegisterRequest(
                "invalid_email_format",
                "pwd"
        );

        // When
        final HttpEntity<RegisterRequest> request = new HttpEntity<>(registerRequest);
        final ResponseEntity<RegisterResponse> response = restTemplate.exchange(
                baseUrl + "/auth/register",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<RegisterResponse>() {}
        );

        // Then
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
