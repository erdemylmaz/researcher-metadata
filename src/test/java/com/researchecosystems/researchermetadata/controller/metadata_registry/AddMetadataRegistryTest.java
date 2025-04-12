package com.researchecosystems.researchermetadata.controller.metadata_registry;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.MetadataRegistryType;
import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class AddMetadataRegistryTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private RestTemplate restTemplate;

    @Test
    public void given_EditorToken_when_AddMetadataRegistry_then_StatusCodeIs200() {
        given_AuthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_AddMetadataRegistry_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_AddMetadataRegistry_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_AddMetadataRegistry_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_AddMetadataRegistry_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_AddExistingMetadataRegistry_then_StatusCodeIs422() {
        given_AuthorizedToken_when_AddExistingMetadataRegistry_then_StatusCodeIs422(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_AddMetadataRegistry_then_StatusCodeIs403() {
        // Given

        AddMetadataRegistryRequest body = new AddMetadataRegistryRequest(
                "demo_registry",
                MetadataRegistryType.EDUCATION
        );

        // When
        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(body);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_AddExistingMetadataRegistry_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        AddMetadataRegistryRequest body = new AddMetadataRegistryRequest(
                "already_existing_name",
                MetadataRegistryType.EDUCATION
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        ErrorDTO errorDto = response.getBody();
        assertNotNull(errorDto);

        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_ALREADY_EXIST_ERROR.getStatusCode(),
                response.getStatusCode().value()
        );
        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_ALREADY_EXIST_ERROR.getMessage(),
                errorDto.getMessage()
        );
    }

    private void given_AuthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        AddMetadataRegistryRequest body = new AddMetadataRegistryRequest(
                "demo_registry",
                MetadataRegistryType.EDUCATION
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<MetadataRegistryResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-registry",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        MetadataRegistryResponse metadataRegistryResponse = response.getBody();
        assertNotNull(metadataRegistryResponse);

        assertEquals(body.getName(), metadataRegistryResponse.getName());
        assertEquals(body.getType(), metadataRegistryResponse.getType());
    }

    private void given_UnauthorizedToken_when_AddMetadataRegistry_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        AddMetadataRegistryRequest body = new AddMetadataRegistryRequest(
                "demo_registry",
                MetadataRegistryType.EDUCATION
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataRegistryRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-registry",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        ErrorDTO errorDto = response.getBody();
        assertNotNull(errorDto);

        assertEquals(
                errorDto.getStatus(),
                response.getStatusCode().value()
        );
        assertEquals(
                BusinessExceptions.UNAUTHORIZED.getMessage(),
                errorDto.getMessage()
        );
    }
}
