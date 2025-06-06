package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.PaginationConfig;
import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.PageResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetAllFormsTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private JobApplicationFormRepository jobApplicationFormRepository;
    @Autowired
    private PaginationConfig paginationConfig;

    @Test
    public void given_JobApplicantToken_when_GetAllForms_then_StatusCodeIs200() {
        given_AuthorizedToken_when_GetAllForms_then_StatusCodeIs200(
                "job_applicant_ready_send_cv@researcher.com"
        );
    }

    @Test
    public void given_HRToken_when_GetAllForms_then_StatusCodeIs200() {
        given_AuthorizedToken_when_GetAllForms_then_StatusCodeIs200(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_GetAllForms_then_StatusCodeIs200() {
        given_UnauthorizedToken_when_GetAllForms_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_GetAllForms_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetAllForms_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetAllForms_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetAllForms_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_GetAllForms_then_StatusCodeIs403() {
        // Given

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_GetAllForms_then_StatusCodeIs200(String email) {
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

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<JobApplicationFormResponse>> response = getRestTemplate().exchange(
                baseUrl + "/form",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<JobApplicationFormResponse> files = response.getBody();
        assertNotNull(files);

        if (user.getRole().equals(UserRole.JOB_APPLICANT)) {
            Page<JobApplicationForm> userFormsPage = jobApplicationFormRepository.findAllByOwnerIdOrderByCreatedDateDesc(user.getId(), pageable);

            assertEquals(files.getTotalElements(), userFormsPage.getTotalElements());
            for(JobApplicationFormResponse responseFile: files.getContent()) {
                assertEquals(responseFile.getOwner().getId(), user.getId());
            }
        } else {
            Page<JobApplicationForm> formsPage = jobApplicationFormRepository.findAll(pageable);

            assertEquals(
                    formsPage.getTotalElements(),
                    files.getTotalElements()
            );
        }
    }

    private void given_UnauthorizedToken_when_GetAllForms_then_StatusCodeIs401(String email) {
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
                baseUrl + "/form",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDTO.getMessage()
        );
    }

}
