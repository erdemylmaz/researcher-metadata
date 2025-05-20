package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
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
    private FileRepository fileRepository;
    @Autowired
    private FileAssociationRepository fileAssociationRepository;

    @Test
    public void given_AdminToken_when_GetOtherUserFile_then_StatusCodeIs200() {
        given_AuthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs200(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialist_when_GetOtherUserFile_then_StatusCodeIs200() {
        given_AuthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs200(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_GetOwnFile_then_StatusCodeIs200() {
        given_AuthorizedEmail_when_GetOwnFile_then_StatusCodeIs200(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetOwnFile_then_StatusCodeIs200() {
        given_AuthorizedEmail_when_GetOwnFile_then_StatusCodeIs200(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetOtherFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_GetOtherFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetOtherUserFile_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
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

        FileInfo fileInfo = fileRepository.findById(
                        fileAssociationRepository
                                .findAllByOwnerId(
                                        user.getId()
                                )
                                .get(0)
                                .getFileInfo()
                                .getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(fileInfo);

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/file/" + fileInfo.getId(),
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs200(String email) {
        // Given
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

        FileInfo fileInfo = fileRepository.findById(
                        fileAssociationRepository
                                .findAllByOwnerId(
                                        otherUser.getId()
                                )
                                .get(0)
                                .getFileInfo()
                                .getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(fileInfo);

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<FileResponse> response = getRestTemplate().exchange(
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

        assertEquals(fileInfo.getId(), file.getFileId());
        assertEquals(fileInfo.getSize(), file.getSize());
        assertEquals(fileInfo.getTitle(), file.getTitle());
        assertEquals(otherUser.getId(), file.getOwner().getId());
    }

    private void given_AuthorizedEmail_when_GetOwnFile_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        FileInfo fileInfo = fileRepository.findById(
                        fileAssociationRepository
                                .findAllByOwnerId(
                                        user.getId()
                                )
                                .get(0)
                                .getFileInfo()
                                .getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(fileInfo);

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<FileResponse> response = getRestTemplate().exchange(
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

        assertEquals(fileInfo.getId(), file.getFileId());
        assertEquals(fileInfo.getSize(), file.getSize());
        assertEquals(fileInfo.getTitle(), file.getTitle());
        assertEquals(user.getId(), file.getOwner().getId());
    }

    private void given_UnauthorizedEmail_when_GetOtherUserFile_then_StatusCodeIs401(String email) {
        // Given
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

        FileInfo fileInfo = fileRepository.findById(
                        fileAssociationRepository
                                .findAllByOwnerId(
                                        otherUser.getId()
                                )
                                .get(0)
                                .getFileInfo()
                                .getId()
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        assertNotNull(fileInfo);

        String userToken = tokenService.getTokenFor(user);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/file/" + fileInfo.getId(),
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
                BusinessExceptions.UNAUTHORIZED.getStatusCode(),
                response.getStatusCode().value()
        );
    }
}
