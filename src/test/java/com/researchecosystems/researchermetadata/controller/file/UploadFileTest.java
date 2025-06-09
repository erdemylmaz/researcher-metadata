package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.FileConfig;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.CooldownErrorDTO;
import com.researchecosystems.researchermetadata.exception.CooldownExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class UploadFileTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private FileConfig fileConfig;

    @Test
    public void given_JobApplicantToken_when_UploadFileOnReadySendCVState_then_StatusCodeIs200() {
        given_JobApplicantToken_when_UploadFileOnValidState_then_StatusCodeIs200(
                "job_applicant_ready_send_cv@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnReadySendCVAfterFirstRejectionState_then_StatusCodeIs200() {
        given_JobApplicantToken_when_UploadFileOnValidState_then_StatusCodeIs200(
                "job_applicant_ready_send_cv_after_first_rejection@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnReadySendFormState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnInvalidState_then_StatusCodeIs422(
                "job_applicant_ready_send_form@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnWaitFormAcceptanceState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_form_acceptance@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnWaitCVAcceptanceState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_cv_acceptance@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnWaitCVAcceptanceAfterFirstRejectionState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnInvalidState_then_StatusCodeIs422(
                "job_applicant_wait_cv_acceptance_after_first_rejection@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnCVRejectionCooldownState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnCooldownState_then_StatusCodeIs422(
                "job_applicant_cv_rejection_cooldown@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UploadFileOnLongTermRejectionCooldownState_then_StatusCodeIs422() {
        given_JobApplicantToken_when_UploadFileOnCooldownState_then_StatusCodeIs422(
                "job_applicant_long_term_rejection_cooldown@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_UploadFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_UploadFile_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_UploadFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_UploadFile_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_UploadFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_UploadFile_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_UploadFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_UploadFile_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_UploadFile_then_StatusCodeIs403() {
        // Given

        try {
            Path filePath = Paths.get(fileConfig.getTestRoot() + "/resume.txt");

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                @Override
                public String getFilename() {
                    return "resume.txt";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<FileResponse> response = getRestTemplate().exchange(
                    baseUrl + "/file/upload?type=" + FileType.CV,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        } catch (IOException e) {
            throw new RuntimeException("Error while giving resume.txt: " + e);
        }
    }

    private void given_AuthorizedEmail_when_UploadFile_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        try {
            Path filePath = Paths.get(fileConfig.getTestRoot() + "/resume.txt");
            MultipartFile file = new MockMultipartFile(
                    "file",
                    "resume.txt",
                    "text/plain",
                    Files.readAllBytes(filePath)
            );

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            body.add("file", fileResource);

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<FileResponse> response = getRestTemplate().exchange(
                    baseUrl + "/file/upload?type=" + FileType.CV,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<FileResponse>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());

            FileResponse fileResponse = response.getBody();
            assertNotNull(fileResponse);

            assertEquals(file.getSize(), fileResponse.getSize());
            assertEquals(file.getOriginalFilename(), fileResponse.getTitle());
            assertEquals(user.getId(), fileResponse.getOwner().getId());
        } catch (IOException e) {
            throw new RuntimeException("Error while giving resume.txt");
        }
    }

    private void given_UnauthorizedEmail_when_UploadFile_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        try {
            Path filePath = Paths.get(fileConfig.getTestRoot() + "/resume.txt");

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                @Override
                public String getFilename() {
                    return "resume.txt";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                    baseUrl + "/file/upload?type=" + FileType.CV,
                    HttpMethod.POST,
                    requestEntity,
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
                    BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                    response.getStatusCode().value()
            );
        } catch (IOException e) {
        }
    }

    private void given_JobApplicantToken_when_UploadFileOnValidState_then_StatusCodeIs200(String email) {
        given_AuthorizedEmail_when_UploadFile_then_StatusCodeIs200(
                email
        );
    }

    private void given_JobApplicantToken_when_UploadFileOnInvalidState_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        try {
            Path filePath = Paths.get(fileConfig.getTestRoot() + "/resume.txt");

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                @Override
                public String getFilename() {
                    return "resume.txt";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<CooldownErrorDTO> response = getRestTemplate().exchange(
                    baseUrl + "/file/upload?type=" + FileType.CV,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );


            // Then
            assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());


            ErrorDTO errorDto = response.getBody();
            assertNotNull(errorDto);

            assertEquals(
                    BusinessExceptions.INVALID_STATE_FOR_CV_SEND.getMessage(),
                    errorDto.getMessage()
            );
            assertEquals(
                    BusinessExceptions.INVALID_STATE_FOR_CV_SEND.getStatusCode(),
                    response.getStatusCode().value()
            );
        } catch (IOException e) {
        }
    }

    private void given_JobApplicantToken_when_UploadFileOnCooldownState_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        try {
            Path filePath = Paths.get(fileConfig.getTestRoot() + "/resume.txt");

            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);
            requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

            body.add("file", new ByteArrayResource(Files.readAllBytes(filePath)) {
                @Override
                public String getFilename() {
                    return "resume.txt";
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, requestHeaders);

            final ResponseEntity<CooldownErrorDTO> response = getRestTemplate().exchange(
                    baseUrl + "/file/upload?type=" + FileType.CV,
                    HttpMethod.POST,
                    requestEntity,
                    new ParameterizedTypeReference<>() {
                    }
            );


            // Then
            assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());


            CooldownErrorDTO errorDto = response.getBody();
            assertNotNull(errorDto);

            assertEquals(
                    CooldownExceptions.CV_COOLDOWN_EXCEPTION.apply(System.currentTimeMillis()).getMessage(),
                    errorDto.getMessage()
            );
            assertEquals(
                    CooldownExceptions.CV_COOLDOWN_EXCEPTION.apply(System.currentTimeMillis()).getStatusCode(),
                    response.getStatusCode().value()
            );
            assertTrue(errorDto.getCooldownDuration() > 0);
        } catch (IOException e) {
        }
    }
}
