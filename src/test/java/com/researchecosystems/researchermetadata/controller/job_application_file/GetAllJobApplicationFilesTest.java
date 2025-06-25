package com.researchecosystems.researchermetadata.controller.job_application_file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.PaginationConfig;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.response.PageResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileInfoRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetAllJobApplicationFilesTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    @Autowired
    private PaginationConfig paginationConfig;

    @Test
    public void given_HRToken_when_GetAllJobApplicationFiles_then_StatusCodeIs200() {
        given_FullAuthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs200(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_GetAllJobApplicationFiles_then_StatusCodeIs401() {
        given_FullAuthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs200(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetAllJobApplicationFiles_then_StatusCodeIs200() {
        // Given
        String email = "job_applicant_wait_cv_acceptance@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        Sort.Direction direction = paginationConfig
                .getDefaultSortDirection().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                paginationConfig.getDefaultPageNumber(),
                paginationConfig.getDefaultPageSize(),
                Sort.by(direction, paginationConfig.getDefaultSortBy()));

        Page<JobApplicationFileInfo> fileInfoPage = jobApplicationFileInfoRepository
                .findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(user.getId(), pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<JobApplicationFileInfoResponse>> response = getRestTemplate().exchange(
                baseUrl + "/cv",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<JobApplicationFileInfoResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.getTotalElements());
        assertEquals(
                fileInfoPage.getTotalElements(),
                files.getTotalElements()
        );
    }

    @Test
    public void given_EditorToken_when_GetAllJobApplicationFiles_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetAllJobApplicantFiles_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_GetAllJobApplicationFiles_then_StatusCodeIs403() {
        // Given

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/cv",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_FullAuthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        Sort.Direction direction = paginationConfig
                .getDefaultSortDirection().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                paginationConfig.getDefaultPageNumber(),
                paginationConfig.getDefaultPageSize(),
                Sort.by(direction, paginationConfig.getDefaultSortBy()));

        Page<JobApplicationFileInfo> fileInfoPage = jobApplicationFileInfoRepository
                .findAll(pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<JobApplicationFileInfoResponse>> response = getRestTemplate().exchange(
                baseUrl + "/cv",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<JobApplicationFileInfoResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.getTotalElements());
        assertEquals(
                fileInfoPage.getTotalElements(),
                files.getTotalElements()
        );
    }

    private void given_UnauthorizedToken_when_GetAllJobApplicationFiles_then_StatusCodeIs401(String email) {
        // Given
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
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/cv",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        ErrorDTO errorDto = response.getBody();
        assertNotNull(errorDto);

        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDto.getMessage()
        );
        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                errorDto.getStatus()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                response.getStatusCode().value()
        );
    }
}
