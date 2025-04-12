package com.researchecosystems.researchermetadata.controller.metadata_value;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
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
import org.springframework.web.client.RestTemplate;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class UpdateMetadataValueTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private MetadataValueRepository metadataValueRepository;

    @Test
    public void given_EditorToken_when_UpdateMetadataValue_then_StatusCodeIs200() {
        given_AuthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_UpdateMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_UpdateMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_UpdateMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_UpdateMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_UpdateNonExistentMetadataValue_then_StatusCodeIs404() {
        given_AuthorizedToken_when_UpdateNonExistentMetadataValue_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_UpdateMetadataValueWithInvalidValue_then_StatusCodeIs422() {
        given_AuthorizedToken_when_UpdateMetadataValueWithInvalidValue_then_StatusCodeIs422(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_UpdateMetadataValue_then_StatusCodeIs403() {
        // Given
        MetadataValue metadataValue = metadataValueRepository
                .findAllByRegistryName("education")
                .get(0);
        assertNotNull(metadataValue);

        String newValue = "Bachelor";
        assertTrue(metadataValue.getRegistry().getType().isValidValue(newValue));

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<MetadataValueResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-value/" + metadataValue.getId() + "?value=" + newValue,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataValue metadataValue = metadataValueRepository
                .findAllByRegistryName("education")
                .get(0);
        assertNotNull(metadataValue);

        String newValue = "Bachelor";
        assertTrue(metadataValue.getRegistry().getType().isValidValue(newValue));

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<MetadataValueResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-value/" + metadataValue.getId() + "?value=" + newValue,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        MetadataValueResponse metadataValueResponse = response.getBody();
        assertNotNull(metadataValueResponse);

        assertEquals(metadataValue.getId(), metadataValueResponse.getId());
        assertEquals(metadataValue.getOwner().getId(), metadataValueResponse.getOwner().getId());
        assertEquals(metadataValue.getRegistry().getType(), metadataValueResponse.getRegistry().getType());
        assertEquals(newValue, metadataValueResponse.getValue());
    }

    private void given_AuthorizedToken_when_UpdateNonExistentMetadataValue_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataValue metadataValue = metadataValueRepository
                .findAllByRegistryName("education")
                .get(0);
        assertNotNull(metadataValue);

        String newValue = "Bachelor";
        assertTrue(metadataValue.getRegistry().getType().isValidValue(newValue));

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value/" + "non_existent_metadata_value_id" + "?value=" + newValue,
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
                BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_AuthorizedToken_when_UpdateMetadataValueWithInvalidValue_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataValue metadataValue = metadataValueRepository
                .findAllByRegistryName("education")
                .get(0);
        assertNotNull(metadataValue);

        String newValue = "invalid_value";
        assertFalse(metadataValue.getRegistry().getType().isValidValue(newValue));

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value/" + metadataValue.getId() + "?value=" + newValue,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_UnauthorizedToken_when_UpdateMetadataValue_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataValue metadataValue = metadataValueRepository
                .findAllByRegistryName("education")
                .get(0);
        assertNotNull(metadataValue);

        String newValue = "Bachelor";
        assertTrue(metadataValue.getRegistry().getType().isValidValue(newValue));

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<MetadataValueResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-value/" + metadataValue.getId() + "?value=" + newValue,
                HttpMethod.PUT,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
