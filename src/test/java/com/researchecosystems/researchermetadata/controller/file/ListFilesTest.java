package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDto;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.CVFileRepository;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class ListFilesTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private CVFileRepository cvFileRepository;
    @Autowired
    private RestTemplate restTemplate;

    @Test
    public void given_HRSpecialistToken_when_ListFiles_then_StatusCodeIs200() {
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
        final ResponseEntity<List<FileResponse>> response = restTemplate.exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.size());
        assertEquals(
                cvFileRepository
                        .findAll()
                        .size(),
                files.size()
        );
    }

    @Test
    public void given_JobApplicantToken_when_ListFiles_then_StatusCodeIs200() {
        // Given
        String email = "job_applicant001@researcher.com";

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
        final ResponseEntity<List<FileResponse>> response = restTemplate.exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.size());
        assertEquals(
                cvFileRepository
                        .findAllByOwnerId(
                                user.getId()
                        )
                        .size(),
                files.size()
        );

        for (FileResponse file : files) {
            assertEquals(
                    file
                            .getOwner()
                            .getId(),
                    user.getId()
            );
        }
    }

    @Test
    public void given_JobApplicantToken_when_ListFiles_then_StatusCodeIs200_and_NoCV() {
        // Given
        String email = "job_applicant002@researcher.com";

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
        final ResponseEntity<List<FileResponse>> response = restTemplate.exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertEquals(0, files.size());
        assertEquals(
                cvFileRepository
                        .findAllByOwnerId(
                                user.getId()
                        )
                        .size(),
                files.size()
        );
    }

    @Test
    public void given_AdminToken_when_ListFiles_then_StatusCodeIs200() {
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
        final ResponseEntity<List<FileResponse>> response = restTemplate.exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.size());
        assertEquals(
                cvFileRepository
                        .findAll()
                        .size(),
                files.size()
        );
    }

    @Test
    public void given_Non__Admin__JobApplicant__HRSpecialist__Token_when_ListFiles_then_StatusCodeIs401() {
        for (UserRole role : UserRole.values()) {
            switch (role) {
                case ADMIN:
                case JOB_APPLICANT:
                case HR_SPECIALIST:
                    continue;
            }
            // Given
            String email = String.format(
                    "%s001@researcher.com",
                    role.name().toLowerCase()
            );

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
            final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                    baseUrl + "/file/",
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

            ErrorDto errorDto = response.getBody();
            assertNotNull(errorDto);

            assertEquals(
                    BusinessExceptions.UNAUTHORIZED.getMessage(),
                    errorDto.getMessage()
            );
            assertEquals(
                    BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                    response.getStatusCode().value()
            );
        }
    }

    @Test
    public void given_NoToken_when_ListFiles_then_StatusCodeIs403() {
        // Given

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
