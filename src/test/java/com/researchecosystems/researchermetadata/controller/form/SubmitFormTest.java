package com.researchecosystems.researchermetadata.controller.form;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.CooldownErrorDTO;
import com.researchecosystems.researchermetadata.exception.CooldownExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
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

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class SubmitFormTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnReadySendFormState_then_StatusCodeIs200() {
        given_AuthorizedToken_when_SubmitFormOnValidState_then_StatusCodeIs200(
                "job_applicant_ready_send_form@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnReadySendCVState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_ready_send_cv@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnReadySendCVAfterFirstRejectionState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_ready_send_cv_after_first_rejection@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnWaitFormAcceptanceState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_form_acceptance@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnWaitCVAcceptanceState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_cv_acceptance@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnWaitCVAcceptanceAfterFirstRejectionState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_cv_acceptance_after_first_rejection@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnCVRejectionCooldownState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(
                "job_applicant_cv_rejection_cooldown@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_SubmitFormOnLongTermRejectionCooldownState_then_StatusCodeIs422() {
        given_AuthorizedToken_when_SubmitFormOnCooldownState_then_StatusCodeIs422(
                "job_applicant_long_term_rejection_cooldown@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_SubmitForm_then_StatusCodeIs403() {
        // Given
        JobApplicationFormRequest body = new JobApplicationFormRequest();
        body.setName("RANDOM NAME");
        body.setAssociatedSchoolName("RANDOM SCHOOL NAME");
        body.setEducationLevel(EducationLevel.NOT_DECLARED);
        body.setExternalApiId("random_api_id");

        // When
        final HttpEntity<JobApplicationFormRequest> request = new HttpEntity<>(body);
        final ResponseEntity<CooldownErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_SubmitFormOnValidState_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormRequest body = new JobApplicationFormRequest();
        body.setName("RANDOM NAME");
        body.setAssociatedSchoolName("RANDOM SCHOOL NAME");
        body.setEducationLevel(EducationLevel.NOT_DECLARED);
        body.setExternalApiId("random_api_id");

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JobApplicationFormRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<JobApplicationFormResponse> response = getRestTemplate().exchange(
                baseUrl + "/form",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        JobApplicationFormResponse formResponse = response.getBody();
        assertNotNull(formResponse);

        assertEquals(formResponse.getOwner().getId(), user.getId());
        assertEquals(ReviewStatus.WAITING_FOR_ACCEPTANCE, formResponse.getStatus());

        User formOwner = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        UserJobApplicationInfo formOwnerJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(formOwner.getId());
        assertEquals(JobApplicationStateName.WAIT_FORM_ACCEPTANCE, formOwnerJobApplicationInfo.getJobApplicationStateName());
    }

    private void given_AuthorizedToken_when_SubmitFormOnInvalidState_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormRequest body = new JobApplicationFormRequest();
        body.setName("RANDOM NAME");
        body.setAssociatedSchoolName("RANDOM SCHOOL NAME");
        body.setEducationLevel(EducationLevel.NOT_DECLARED);
        body.setExternalApiId("random_api_id");

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JobApplicationFormRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form",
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
                BusinessExceptions.INVALID_STATE_FOR_FORM_SEND.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                errorDTO.getStatus()
        );
    }

    private void given_AuthorizedToken_when_SubmitFormOnCooldownState_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        JobApplicationFormRequest body = new JobApplicationFormRequest();
        body.setName("RANDOM NAME");
        body.setAssociatedSchoolName("RANDOM SCHOOL NAME");
        body.setEducationLevel(EducationLevel.NOT_DECLARED);
        body.setExternalApiId("random_api_id");

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JobApplicationFormRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<CooldownErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/form",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        CooldownErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                CooldownExceptions.FORM_COOLDOWN_EXCEPTION.apply(System.currentTimeMillis()).getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                errorDTO.getStatus()
        );
        assertTrue(errorDTO.getCooldownDuration() > 0);
    }
}
