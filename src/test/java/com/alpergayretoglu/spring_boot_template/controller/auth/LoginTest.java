package com.alpergayretoglu.spring_boot_template.controller.auth;

import com.alpergayretoglu.spring_boot_template.BaseIntegrationTest;
import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.exception.BusinessExceptions;
import com.alpergayretoglu.spring_boot_template.exception.ErrorDto;
import com.alpergayretoglu.spring_boot_template.model.enums.UserRole;
import com.alpergayretoglu.spring_boot_template.model.request.LoginRequest;
import com.alpergayretoglu.spring_boot_template.model.response.LoginResponse;
import com.alpergayretoglu.spring_boot_template.repository.UserRepository;
import com.alpergayretoglu.spring_boot_template.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class LoginTest extends BaseIntegrationTest {
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtService jwtService;

    @Test
    public void given_NoToken_when_Login_then_StatusCodeIs200() {
        // Given
        LoginRequest loginRequest = new LoginRequest(
                "hr001@researcher.com",
                "hr001_password"
        );

        // When
        final HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest);
        final ResponseEntity<LoginResponse> response = restTemplate.exchange(
                baseUrl + "/auth/login",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<LoginResponse>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        LoginResponse loginResponse = response.getBody();
        assertNotNull(loginResponse);
        assertNotNull(loginResponse.getId());
        assertNotNull(loginResponse.getToken());

        User loggedUser = userRepository
                .findById(loginResponse.getId())
                .orElseThrow(
                        () -> new RuntimeException("User with given id not found for logged in user.")
                );
        User actualUser = userRepository
                .findByEmail(loginRequest.getEmail())
                .orElseThrow(
                        () -> new RuntimeException("User with given id not found for logged in user.")
                );
        assertNotNull(loggedUser);
        assertNotNull(actualUser);

        assertEquals(actualUser.getEmail(), loggedUser.getEmail());
        assertEquals(actualUser.getId(), loggedUser.getId());
        assertEquals(
                jwtService
                        .createToken(actualUser.getId()),
                loginResponse.getToken()
                );
        assertEquals(UserRole.HR_SPECIALIST, loggedUser.getRole());
    }

    @Test
    public void given_NoToken_when_LoginWithNonExistentEmail_then_StatusCodeIs422() {
        // Given
        LoginRequest loginRequest = new LoginRequest(
                "email_not_exist@test.com",
                "pwd"
        );

        // When
        final HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest);
        final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                baseUrl + "/auth/login",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<ErrorDto>() {}
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        ErrorDto errorDto = response.getBody();
        assertNotNull(errorDto);

        assertEquals(BusinessExceptions.INVALID_CREDENTIALS.getStatusCode(), errorDto.getStatus());
        assertEquals(BusinessExceptions.INVALID_CREDENTIALS.getMessage(), errorDto.getMessage());
    }

    @Test
    public void given_NoToken_when_LoginWithInvalidPassword_then_StatusCodeIs422() {
        // Given
        LoginRequest loginRequest = new LoginRequest(
                "hr001@researcher.com",
                "invalid_password"
        );

        // When
        final HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest);
        final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                baseUrl + "/auth/login",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<ErrorDto>() {}
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        ErrorDto errorDto = response.getBody();
        assertNotNull(errorDto);

        assertEquals(BusinessExceptions.INVALID_CREDENTIALS.getStatusCode(), errorDto.getStatus());
        assertEquals(BusinessExceptions.INVALID_CREDENTIALS.getMessage(), errorDto.getMessage());
    }
}
