package com.researchecosystems.researchermetadata.controller.file;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.PaginationConfig;
import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.PageResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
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
public class ListFilesTest extends BaseIntegrationTest {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private FileRepository fileRepository;
    @Autowired
    private FileAssociationRepository fileAssociationRepository;
    @Autowired
    private PaginationConfig paginationConfig;

    @Test
    public void given_HRSpecialistToken_when_ListFiles_then_StatusCodeIs200() {
        // Given
        String email = "hr_specialist001@researcher.com";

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

        Page<FileAssociation> fileAssociationPage = fileAssociationRepository
                .findAll(pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<FileResponse>> response = getRestTemplate().exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.getTotalElements());
        assertEquals(
                fileAssociationPage.getTotalElements(),
                files.getTotalElements()
        );
    }

    @Test
    public void given_JobApplicantToken_when_ListFiles_then_StatusCodeIs200() {
        // Given
        String email = "job_applicant001@researcher.com";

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

        Page<FileAssociation> fileAssociationPage = fileAssociationRepository
                .findAllByOwnerId(user.getId(), pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<FileResponse>> response = getRestTemplate().exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.getTotalElements());
        assertEquals(
                fileAssociationPage.getTotalElements(),
                files.getTotalElements()
        );

        for (FileResponse file : files.getContent()) {
            assertEquals(
                    file
                            .getOwner()
                            .getId(),
                    user.getId()
            );
        }
    }

    @Test
    public void given_JobApplicantToken_when_ListFiles_then_StatusCodeIs200_and_NoFile() {
        // Given
        String email = "job_applicant002@researcher.com";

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

        Page<FileAssociation> fileAssociationPage = fileAssociationRepository
                .findAllByOwnerId(user.getId(), pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<FileResponse>> response = getRestTemplate().exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertEquals(0, files.getTotalElements());
        assertEquals(
                fileAssociationPage.getTotalElements(),
                files.getTotalElements()
        );
    }

    @Test
    public void given_AdminToken_when_ListFiles_then_StatusCodeIs200() {
        // Given
        String email = "admin001@researcher.com";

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

        Page<FileAssociation> fileAssociationPage = fileAssociationRepository
                .findAll(pageable);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<FileResponse>> response = getRestTemplate().exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<FileResponse> files = response.getBody();
        assertNotNull(files);

        assertNotEquals(0, files.getTotalElements());
        assertEquals(
                fileAssociationPage.getTotalElements(),
                files.getTotalElements()
        );
    }

    @Test
    public void given_EditorToken_when_ListFiles_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_ListFiles_then_StatusCodeIs401(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_ListFiles_then_StatusCodeIs401() {
        given_UnauthorizedEmail_when_ListFiles_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_ListFiles_then_StatusCodeIs403() {
        // Given

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/file/",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_UnauthorizedEmail_when_ListFiles_then_StatusCodeIs401(String email) {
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
                baseUrl + "/file/",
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
