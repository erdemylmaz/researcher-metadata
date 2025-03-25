package com.alpergayretoglu.spring_boot_template.controller.user;

import com.alpergayretoglu.spring_boot_template.BaseIntegrationTest;
import com.alpergayretoglu.spring_boot_template.entity.User;
import com.alpergayretoglu.spring_boot_template.exception.ErrorDto;
import com.alpergayretoglu.spring_boot_template.model.response.UserResponse;
import com.alpergayretoglu.spring_boot_template.repository.UserRepository;
import com.alpergayretoglu.spring_boot_template.service.helper.TokenService;
import com.alpergayretoglu.spring_boot_template.service.helper.UserMapper;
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
    @Autowired
    private UserMapper userMapper;

    @Test
    public void given_UserToken_when_GetOtherUser_then_StatusCodeIs200() {
        // Given
        String email = "hr001@researcher.com";
        String otherEmail = "editor001@researcher.com";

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
                new ParameterizedTypeReference<UserResponse>() {}
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        UserResponse userResponse = response.getBody();
        assertNotNull(userResponse);

        assertEquals(otherUser.getId(), userResponse.getId());
        assertEquals(otherUser.getEmail(), userResponse.getEmail());
        assertEquals(otherUser.getRole(), userResponse.getRole());
    }

    @Test
    public void given_NoToken_when_GetUser_then_StatusCodeIs403() {
        // Given
        String email = "hr001@researcher.com";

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
                new ParameterizedTypeReference<UserResponse>() {}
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
                new ParameterizedTypeReference<ErrorDto>() {}
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
