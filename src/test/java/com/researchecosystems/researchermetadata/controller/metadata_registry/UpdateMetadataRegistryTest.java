package com.researchecosystems.researchermetadata.controller.metadata_registry;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class UpdateMetadataRegistryTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private MetadataRegistryRepository metadataRegistryRepository;

    @Test
    public void given_EditorToken_when_UpdateTask_then_StatusCodeIs200() {
        given_AuthorizedToken_when_UpdateTask_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_UpdateTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateTask_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_UpdateTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateTask_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UpdateTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateTask_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_UpdateTask_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateTask_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_UpdateNonExistentTask_then_StatusCodeIs404() {
        given_AuthorizedToken_when_UpdateNonExistentTask_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_UpdateTask_then_StatusCodeIs403() {
        // Given
        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findAll()
                .get(0);

        String newName = "new_registry_name";

        // When
        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId() + "?name=" + newName,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_UpdateTask_then_StatusCodeIs200(String email) {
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

        String newName = "new_registry_name";

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<MetadataRegistryResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId() + "?name=" + newName,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        MetadataRegistryResponse updatedRegistry = response.getBody();
        assertNotNull(updatedRegistry);

        assertEquals(metadataRegistry.getId(), updatedRegistry.getId());
        assertEquals(newName, updatedRegistry.getName());
        assertEquals(metadataRegistry.getType(), updatedRegistry.getType());
    }

    private void given_AuthorizedToken_when_UpdateNonExistentTask_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        String invalid_id = "invalid_registry_id";
        String newName = "new_registry_name";

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry/" + invalid_id + "?name=" + newName,
                HttpMethod.PUT,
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

    private void given_UnauthorizedToken_when_UpdateTask_then_StatusCodeIs401(String email) {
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
        String newName = "new_registry_name";

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry/" + metadataRegistry.getId() + "?name=" + newName,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
