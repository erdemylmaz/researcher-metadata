package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.FileInfo;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetFileTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private CVFileRepository cvFileRepository;
    @Autowired
    private RestTemplate restTemplate;

    @Test
    public void given_Admin__HRSpecialist__Token_when_GetOtherUserFile_then_StatusCodeIs200() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case ADMIN:
                case HR_SPECIALIST:
                    // Given
                    String email = String.format(
                            "%s001@researcher.com",
                            userRole.name().toLowerCase()
                    );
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

                    FileInfo fileInfo = cvFileRepository
                            .findAllByOwnerId(
                                    otherUser.getId()
                            ).get(0);
                    assertNotNull(fileInfo);

                    String userToken = tokenService.getTokenFor(user);

                    // When
                    HttpHeaders requestHeaders = new HttpHeaders();
                    requestHeaders.add("Authorization", "Bearer " + userToken);

                    final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
                    final ResponseEntity<FileResponse> response = restTemplate.exchange(
                            baseUrl + "/file/" + fileInfo.getId(),
                            HttpMethod.GET,
                            request,
                            new ParameterizedTypeReference<>() {
                            }
                    );

                    // Then
                    assertEquals(HttpStatus.OK, response.getStatusCode());

                    FileResponse file = response.getBody();
                    assertNotNull(file);

                    assertEquals(fileInfo.getId(), file.getId());
                    assertEquals(fileInfo.getSize(), file.getSize());
                    assertEquals(fileInfo.getTitle(), file.getTitle());
                    assertEquals(fileInfo.getOwner().getId(), file.getOwner().getId());
            }
        }
    }

    @Test
    public void given_HRSpecialist__JobApplicant__Token_when_GetOwnFile_then_StatusCodeIs200() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case JOB_APPLICANT:
                case HR_SPECIALIST:
                    // Given
                    String email = String.format(
                            "%s001@researcher.com",
                            userRole.name().toLowerCase()
                    );

                    User user = userRepository
                            .findByEmail(email)
                            .orElseThrow(
                                    () -> new RuntimeException("Invalid Test Data Provided")
                            );

                    FileInfo fileInfo = cvFileRepository
                            .findAllByOwnerId(
                                    user.getId()
                            ).get(0);
                    assertNotNull(fileInfo);

                    String userToken = tokenService.getTokenFor(user);

                    // When
                    HttpHeaders requestHeaders = new HttpHeaders();
                    requestHeaders.add("Authorization", "Bearer " + userToken);

                    final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
                    final ResponseEntity<FileResponse> response = restTemplate.exchange(
                            baseUrl + "/file/" + fileInfo.getId(),
                            HttpMethod.GET,
                            request,
                            new ParameterizedTypeReference<>() {
                            }
                    );

                    // Then
                    assertEquals(HttpStatus.OK, response.getStatusCode());

                    FileResponse file = response.getBody();
                    assertNotNull(file);

                    assertEquals(fileInfo.getId(), file.getId());
                    assertEquals(fileInfo.getSize(), file.getSize());
                    assertEquals(fileInfo.getTitle(), file.getTitle());
                    assertEquals(fileInfo.getOwner().getId(), file.getOwner().getId());
            }
        }
    }

    @Test
    public void given_JobApplicantToken_when_GetOtherUserFile_then_StatusCodeIs401() {
        for (UserRole userRole : UserRole.values()) {
            if (!userRole.equals(UserRole.JOB_APPLICANT)) {
                continue;
            }
            // Given
            String email = String.format(
                    "%s001@researcher.com",
                    userRole.name().toLowerCase()
            );
            String otherEmail = "hr_specialist001@researcher.com";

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

            FileInfo fileInfo = cvFileRepository
                    .findAllByOwnerId(
                            otherUser.getId()
                    ).get(0);
            assertNotNull(fileInfo);

            String userToken = tokenService.getTokenFor(user);

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                    baseUrl + "/file/" + fileInfo.getId(),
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
    public void given_NoToken_when_GetFile_then_StatusCodeIs403() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        FileInfo fileInfo = cvFileRepository
                .findAllByOwnerId(
                        user.getId()
                ).get(0);
        assertNotNull(fileInfo);

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDto> response = restTemplate.exchange(
                baseUrl + "/file/" + fileInfo.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
