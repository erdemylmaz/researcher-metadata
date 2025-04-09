package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.repository.CVFileRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class DownloadFileTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CVFileRepository cvFileRepository;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private TokenService tokenService;

    @Test
    public void given_Admin__HRSpecialist__JobApplicant__Token_when_DownloadFile_then_StatusCodeIs200() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case ADMIN:
                case HR_SPECIALIST:
                case JOB_APPLICANT:
                    // Given
                    String email = String.format(
                            "%s001@researcher.com",
                            userRole.name().toLowerCase()
                    );
                    String jobApplicantEmail = "job_applicant001@researcher.com";

                    User user = userRepository
                            .findByEmail(email)
                            .orElseThrow(
                                    () -> new RuntimeException("Invalid Test Data Provided")
                            );
                    User jobApplicantUser = userRepository
                            .findByEmail(jobApplicantEmail)
                            .orElseThrow(
                                    () -> new RuntimeException("Invalid Test Data Provided")
                            );

                    String userToken = tokenService.getTokenFor(user);

                    FileInfo file = cvFileRepository
                            .findAllByOwnerId(
                                    jobApplicantUser.getId()
                            ).get(0);
                    assertNotNull(file);

                    String fileId = file.getId();

                    // When
                    HttpHeaders requestHeaders = new HttpHeaders();
                    requestHeaders.add("Authorization", "Bearer " + userToken);

                    final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
                    final ResponseEntity<Resource> response = restTemplate.exchange(
                            baseUrl + "/file/download/" + fileId,
                            HttpMethod.GET,
                            request,
                            new ParameterizedTypeReference<>() {
                            }
                    );

                    // Then
                    assertEquals(HttpStatus.OK, response.getStatusCode());

                    Resource resource = response.getBody();
                    assertNotNull(resource);
                    assertNotNull(resource.getFilename());
                    assertEquals(file.getTitle(), resource.getFilename());

                    try (InputStream inputStream = resource.getInputStream()) {
                        byte[] bytes = inputStream.readAllBytes();
                        assertEquals(file.getSize(), bytes.length);
                    } catch (IOException e) {
                        fail("Error while extracting file from response: " + e.getMessage());
                    }
            }
        }
    }

    @Test
    public void given_Non__Admin__HRSpecialist__JobApplicant__Token_when_DownloadFile_then_StatusCodeIs401() {
        for (UserRole userRole : UserRole.values()) {
            switch (userRole) {
                case ADMIN:
                case HR_SPECIALIST:
                case JOB_APPLICANT:
                    continue;
            }
            // Given
            String email = String.format(
                    "%s001@researcher.com",
                    userRole.name().toLowerCase()
            );
            String jobApplicantEmail = "job_applicant001@researcher.com";

            User user = userRepository
                    .findByEmail(email)
                    .orElseThrow(
                            () -> new RuntimeException("Invalid Test Data Provided")
                    );
            User jobApplicantUser = userRepository
                    .findByEmail(jobApplicantEmail)
                    .orElseThrow(
                            () -> new RuntimeException("Invalid Test Data Provided")
                    );

            String userToken = tokenService.getTokenFor(user);

            FileInfo file = cvFileRepository
                    .findAllByOwnerId(
                            jobApplicantUser.getId()
                    ).get(0);
            assertNotNull(file);

            String fileId = file.getId();

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<Resource> response = restTemplate.exchange(
                    baseUrl + "/file/download/" + fileId,
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        }
    }

    @Test
    public void given_NoToken_when_DownloadFile_then_StatusCodeIs403() {
        // Given
        String jobApplicantEmail = "job_applicant001@researcher.com";

        User jobApplicantUser = userRepository
                .findByEmail(jobApplicantEmail)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        FileInfo file = cvFileRepository
                .findAllByOwnerId(
                        jobApplicantUser.getId()
                ).get(0);
        assertNotNull(file);

        String fileId = file.getId();

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<Resource> response = restTemplate.exchange(
                baseUrl + "/file/download/" + fileId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}