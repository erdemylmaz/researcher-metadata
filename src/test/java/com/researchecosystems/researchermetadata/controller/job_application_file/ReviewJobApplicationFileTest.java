package com.researchecosystems.researchermetadata.controller.job_application_file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class ReviewJobApplicationFileTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private JobApplicationFileReviewRepository jobApplicationFileReviewRepository;

    @Test
    public void given_HRToken_when_RejectJobApplicationFile_then_StatusCodeIs200() {
        // Given
        String email = "job_applicant_wait_cv_acceptance@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        List<JobApplicationFileReview> waitingFiles = jobApplicationFileReviewRepository
                .findAll()
                .stream()
                .filter((r) -> r.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList());
        assertFalse(waitingFiles.isEmpty());
        JobApplicationFileReview review = waitingFiles.get(0);
        JobApplicationFileInfo fileInfo = review.getJobApplicationFileInfo();

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);
        body.setMessage("<REJECTION_MESSAGE>");

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<JobApplicationFileInfoResponse> response = getRestTemplate().exchange(
                baseUrl + "/cv/" + fileInfo.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFileInfoResponse fileInfoResponse = response.getBody();
        assertNotNull(fileInfoResponse);

        assertEquals(fileInfoResponse.getId(), fileInfo.getId());
        assertEquals(fileInfoResponse.getFileId(), fileInfo.getId());
        assertEquals(fileInfoResponse.getOwner().getId(), user.getId());
        assertEquals(fileInfoResponse.getStatus(), ReviewStatus.REJECTED);
    }

    @Test
    public void given_HRToken_when_AcceptJobApplicationFile_then_StatusCodeIs200() {
        // Given
        String email = "job_applicant_wait_cv_acceptance@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        List<JobApplicationFileReview> waitingFiles = jobApplicationFileReviewRepository
                .findAll()
                .stream()
                .filter((r) -> r.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList());
        assertFalse(waitingFiles.isEmpty());
        JobApplicationFileReview review = waitingFiles.get(0);
        JobApplicationFileInfo fileInfo = review.getJobApplicationFileInfo();

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(true);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<JobApplicationFileInfoResponse> response = getRestTemplate().exchange(
                baseUrl + "/cv/" + fileInfo.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFileInfoResponse fileInfoResponse = response.getBody();
        assertNotNull(fileInfoResponse);

        assertEquals(fileInfoResponse.getId(), fileInfo.getId());
        assertEquals(fileInfoResponse.getFileId(), fileInfo.getId());
        assertEquals(fileInfoResponse.getOwner().getId(), user.getId());
        assertEquals(fileInfoResponse.getStatus(), ReviewStatus.APPROVED);
        assertEquals(fileInfoResponse.getOwner().getRole(), UserRole.RESEARCHER);


    }

    @Test
    public void given_HRToken_when_RejectJobApplicationFileWithInvalidBody_then_StatusCodeIs422() {
        // Given
        String email = "job_applicant_wait_cv_acceptance@researcher.com";

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        List<JobApplicationFileReview> waitingFiles = jobApplicationFileReviewRepository
                .findAll()
                .stream()
                .filter((r) -> r.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList());
        assertFalse(waitingFiles.isEmpty());
        JobApplicationFileReview review = waitingFiles.get(0);
        JobApplicationFileInfo fileInfo = review.getJobApplicationFileInfo();

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/cv/" + fileInfo.getId() + "/review",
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
    public void given_EditorToken_when_ReviewJobApplicationFile_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewJobApplicationFile_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_ReviewJobApplicationFile_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewJobApplicationFile_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_ReviewJobApplicationFile_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_ReviewJobApplicationFile_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_ReviewJobApplicationFile_then_StatusCodeIs403() {
        // Given
        List<JobApplicationFileReview> waitingFiles = jobApplicationFileReviewRepository
                .findAll()
                .stream()
                .filter((r) -> r.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList());
        assertFalse(waitingFiles.isEmpty());
        JobApplicationFileReview review = waitingFiles.get(0);
        JobApplicationFileInfo fileInfo = review.getJobApplicationFileInfo();

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);

        // When
        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/cv/" + fileInfo.getId() + "/review",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_UnauthorizedToken_when_ReviewJobApplicationFile_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        List<JobApplicationFileReview> waitingFiles = jobApplicationFileReviewRepository
                .findAll()
                .stream()
                .filter((r) -> r.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE))
                .collect(Collectors.toList());
        assertFalse(waitingFiles.isEmpty());
        JobApplicationFileReview review = waitingFiles.get(0);
        JobApplicationFileInfo fileInfo = review.getJobApplicationFileInfo();

        ReviewRequest body = new ReviewRequest();
        body.setAccepted(false);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<ReviewRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/cv/" + fileInfo.getId() + "/review",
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
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                errorDTO.getStatus()
        );
    }
}
