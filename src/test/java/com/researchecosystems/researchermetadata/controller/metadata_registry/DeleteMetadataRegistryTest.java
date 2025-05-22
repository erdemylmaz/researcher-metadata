package com.researchecosystems.researchermetadata.controller.metadata_registry;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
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

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class DeleteMetadataRegistryTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private MetadataRegistryRepository metadataRegistryRepository;
    @Autowired
    private MetadataValueRepository metadataValueRepository;

    @Test
    public void given_EditorToken_when_DeleteTask_then_StatusCodeIs200() {
        given_AuthorizedToken_when_DeleteTask_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_DeleteTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_DeleteTask_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_DeleteTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_DeleteTask_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_DeleteTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_DeleteTask_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_DeleteTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_DeleteTask_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_DeleteNonExistentTask_then_StatusCodeIs404() {
        given_AuthorizedToken_when_DeleteNonExistentTask_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_DeleteTask_then_StatusCodeIs403() {
        // Given
        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findAll()
                .get(0);

        // When
        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId(),
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_DeleteTask_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findAll()
                .stream()
                .filter((r) -> !r.getName().equals("external_api_id"))
                .collect(Collectors.toList())
                .get(0);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<MetadataRegistryResponse> response = getRestTemplate().exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId(),
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        MetadataRegistryResponse metadataRegistryResponse = response.getBody();
        assertNotNull(metadataRegistryResponse);

        assertEquals(metadataRegistry.getId(), metadataRegistryResponse.getId());
        assertEquals(metadataRegistry.getName(), metadataRegistryResponse.getName());
        assertEquals(metadataRegistry.getType(), metadataRegistryResponse.getType());

        assertFalse(metadataRegistryRepository
                .findById(metadataRegistry.getId())
                .isPresent()
        );
        assertEquals(
                0,
                metadataValueRepository
                        .findAllByRegistryId(metadataRegistry.getId())
                        .size()
        );
    }

    private void given_AuthorizedToken_when_DeleteNonExistentTask_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        String nonExistentRegistryId = "non_existent_registry_id";

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/metadata-registry/" + nonExistentRegistryId,
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR.getMessage(),
                errorDTO.getMessage()
        );
    }

    private void given_UnauthorizedToken_when_DeleteTask_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findAll()
                .get(0);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId(),
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

    }
}
