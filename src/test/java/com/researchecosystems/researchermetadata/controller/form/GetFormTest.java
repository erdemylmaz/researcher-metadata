package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetFormTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private JobApplicationFormRepository jobApplicationFormRepository;
    @Autowired
    private JobApplicationFormReviewRepository jobApplicationFormReviewRepository;

    @Test
    public void given_HRToken_when_GetForm_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationForm form = jobApplicationFormRepository
                .findAll()
                .get(0);
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        form.getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(form);
        assertNotNull(review);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<JobApplicationFormResponse> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFormResponse formResponse = response.getBody();
        assertNotNull(formResponse);

        assertEquals(formResponse.getOwner().getId(), form.getOwner().getId());
        assertEquals(formResponse.getStatus(), review.getStatus());
        assertEquals(formResponse.getId(), form.getId());
    }

    @Test
    public void given_JobApplicantToken_when_GetOwnForm_then_StatusCodeIs200() {
        given_AuthorizedToken_when_GetOwnForm_then_StatusCodeIs200(
                "job_applicant_ready_send_cv@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetOtherForm_then_StatusCodeIs401() {
        given_AuthorizedToken_when_GetOtherForm_then_StatusCodeIs401(
                "job_applicant_ready_send_cv@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_GetForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetForm_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetForm_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_GetForm_then_StatusCodeIs403() {
        // Given
        JobApplicationForm form = jobApplicationFormRepository
                .findAll()
                .get(0);
        assertNotNull(form);

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_GetOwnForm_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationForm form = jobApplicationFormRepository
                .findAllByOwnerIdOrderByCreatedDateDesc(
                        user.getId()
                )
                .get(0);
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        form.getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(form);
        assertNotNull(review);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<JobApplicationFormResponse> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFormResponse formResponse = response.getBody();
        assertNotNull(formResponse);

        assertEquals(formResponse.getOwner().getId(), user.getId());
        assertEquals(formResponse.getStatus(), review.getStatus());
        assertEquals(formResponse.getId(), form.getId());
    }

    private void given_AuthorizedToken_when_GetOtherForm_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationForm otherForm = jobApplicationFormRepository
                .findAll()
                .stream()
                .filter(f -> !f.getOwner().getId().equals(user.getId()))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        otherForm.getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(otherForm);
        assertNotNull(review);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + otherForm.getId(),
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
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                errorDTO.getStatus()
        );
    }

    private void given_UnauthorizedToken_when_GetForm_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationForm form = jobApplicationFormRepository
                .findAll()
                .stream()
                .filter(f -> !f.getOwner().getId().equals(user.getId()))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        form.getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(form);
        assertNotNull(review);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId(),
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
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                errorDTO.getStatus()
        );
    }
}
