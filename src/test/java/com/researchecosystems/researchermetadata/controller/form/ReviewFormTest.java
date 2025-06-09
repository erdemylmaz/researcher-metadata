package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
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
public class ReviewFormTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private JobApplicationFormReviewRepository jobApplicationFormReviewRepository;
    @Autowired
    private JobApplicationFormRepository jobApplicationFormRepository;
    @Autowired
    private UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    @Test
    public void given_HRToken_when_ApproveForm_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findAll()
                .stream()
                .filter((f) -> f.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationForm form = review.getJobApplicationForm();
        assertNotNull(form);
        assertNotNull(review);
        assertEquals(review.getStatus(), ReviewStatus.WAITING_FOR_ACCEPTANCE);

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(true);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<JobApplicationFormResponse> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFormResponse formResponse = response.getBody();
        assertNotNull(formResponse);

        assertEquals(formResponse.getOwner().getId(), form.getOwner().getId());
        assertEquals(formResponse.getStatus(), ReviewStatus.APPROVED);
        assertEquals(formResponse.getId(), form.getId());

        User formOwner = userRepository
                .findById(
                        form.getOwner().getId()
                ).orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        UserJobApplicationInfo formOwnerJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(formOwner.getId());
        assertEquals(formOwnerJobApplicationInfo.getJobApplicationStateName(), JobApplicationStateName.READY_SEND_CV);

        jobApplicationFormRepository.save(form);
        jobApplicationFormReviewRepository.save(review);
        formOwnerJobApplicationInfo.setJobApplicationStateName(JobApplicationStateName.WAIT_FORM_ACCEPTANCE);
        userJobApplicationInfoRepository.save(formOwnerJobApplicationInfo);
    }

    @Test
    public void given_HRToken_when_RejectForm_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findAll()
                .stream()
                .filter((f) -> f.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationForm form = review.getJobApplicationForm();
        assertNotNull(form);
        assertNotNull(review);
        assertEquals(review.getStatus(), ReviewStatus.WAITING_FOR_ACCEPTANCE);

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);
        body.setMessage("<REJECTION_MESSAGE>");

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<JobApplicationFormResponse> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFormResponse formResponse = response.getBody();
        assertNotNull(formResponse);

        assertEquals(formResponse.getOwner().getId(), form.getOwner().getId());
        assertEquals(formResponse.getStatus(), ReviewStatus.REJECTED);
        assertEquals(formResponse.getId(), form.getId());

        User formOwner = userRepository
                .findById(
                        form.getOwner().getId()
                ).orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        UserJobApplicationInfo formOwnerJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(formOwner.getId());
        assertEquals(formOwnerJobApplicationInfo.getJobApplicationStateName(), JobApplicationStateName.READY_SEND_CV);

        jobApplicationFormRepository.save(form);
        jobApplicationFormReviewRepository.save(review);
        formOwnerJobApplicationInfo.setJobApplicationStateName(JobApplicationStateName.WAIT_FORM_ACCEPTANCE);
        userJobApplicationInfoRepository.save(formOwnerJobApplicationInfo);
    }

    @Test
    public void given_HRToken_when_RejectFormWithInvalidBody_then_StatusCodeIs422() {
        // Given
        String email = "hr_specialist001@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findAll()
                .stream()
                .filter((f) -> f.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationForm form = review.getJobApplicationForm();
        assertNotNull(form);
        assertNotNull(review);
        assertEquals(review.getStatus(), ReviewStatus.WAITING_FOR_ACCEPTANCE);

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.INVALID_REVIEW_BODY.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                BusinessExceptions.INVALID_REVIEW_BODY.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                errorDTO.getStatus()
        );
    }

    @Test
    public void given_JobApplicantToken_when_ReviewForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewForm_then_StatusCodeIs401(
                "job_applicant_wait_form_acceptance@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_ReviewForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewForm_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_ReviewForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewForm_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_ReviewForm_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewForm_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_ReviewForm_then_StatusCodeIs403() {
        // Given
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findAll()
                .stream()
                .filter((f) -> f.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationForm form = review.getJobApplicationForm();
        assertNotNull(form);
        assertNotNull(review);
        assertEquals(review.getStatus(), ReviewStatus.WAITING_FOR_ACCEPTANCE);

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(true);

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_UnauthorizedToken_when_ReviewForm_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findAll()
                .stream()
                .filter((f) -> f.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList())
                .get(0);
        JobApplicationForm form = review.getJobApplicationForm();
        assertNotNull(form);
        assertNotNull(review);
        assertEquals(review.getStatus(), ReviewStatus.WAITING_FOR_ACCEPTANCE);

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(true);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form/" + form.getId() + "/review",
                HttpMethod.POST,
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
