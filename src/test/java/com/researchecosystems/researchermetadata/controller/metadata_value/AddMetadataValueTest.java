package com.researchecosystems.researchermetadata.controller.metadata_value;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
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
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class AddMetadataValueTest extends BaseIntegrationTest {

    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MetadataRegistryRepository metadataRegistryRepository;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private MetadataValueRepository metadataValueRepository;

    @Test
    public void given_EditorToken_when_AddMetadataValue_then_StatusCodeIs200() {
        given_AuthorizedToken_when_AddMetadataValue_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_AddMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataValue_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_AddMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataValue_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_AddMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataValue_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_AddMetadataValue_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_AddMetadataValue_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_AddMetadataValueWithInvalidValue_then_StatusCodeIs422() {
        given_AuthorizedToken_when_AddMetadataValueWithInvalidValue_then_StatusCodeIs422(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_AddMetadataValueWithNonExistentMetadataRegistry_then_StatusCodeIs404() {
        given_AuthorizedToken_when_AddMetadataValueWithNonExistentMetadataRegistry_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_AddMetadataValueWithNonExistentUser_then_StatusCodeIs404() {
        given_AuthorizedToken_when_AddMetadataValueWithNonExistentOwner_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_AddAlreadyExistingMetadataValue_then_StatusCodeIs422() {
        given_AuthorizedToken_when_AddAlreadyExistentMetadataValue_then_StatusCodeIs422(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_AddMetadataValue_then_StatusCodeIs403() {
        // Given
        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findByName("education")
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        String value = "PhD";
        assertTrue(metadataRegistry.getType().isValidValue(value));

        String userId = userRepository
                .findAll()
                .get(0)
                .getId();

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                userId,
                metadataRegistry.getId(),
                value
        );

        // When
        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body);
        final ResponseEntity<MetadataValueResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_AddMetadataValue_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findByName("education")
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        String value = "PhD";
        assertTrue(metadataRegistry.getType().isValidValue(value));

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                user.getId(),
                metadataRegistry.getId(),
                value
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<MetadataValueResponse> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        MetadataValueResponse metadataValueResponse = response.getBody();
        assertNotNull(metadataValueResponse);

        assertEquals(body.getOwnerId(), metadataValueResponse.getOwner().getId());
        assertEquals(body.getRegistryId(), metadataValueResponse.getRegistry().getId());
        assertEquals(body.getValue(), metadataValueResponse.getValue());
    }

    private void given_AuthorizedToken_when_AddMetadataValueWithNonExistentOwner_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findByName("education")
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        String value = "PhD";
        assertTrue(metadataRegistry.getType().isValidValue(value));

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                "non_existent_user_id",
                metadataRegistry.getId(),
                value
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.USER_NOT_FOUND.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.USER_NOT_FOUND.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_AuthorizedToken_when_AddMetadataValueWithInvalidValue_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findByName("education")
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        String value = "invalid_education_value";
        assertFalse(metadataRegistry.getType().isValidValue(value));

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                user.getId(),
                metadataRegistry.getId(),
                value
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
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
                BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_AuthorizedToken_when_AddMetadataValueWithNonExistentMetadataRegistry_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        String value = "value";

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                user.getId(),
                "invalid_registry_id",
                value
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ErrorDTO errorDTO = response.getBody();
        assertNotNull(errorDTO);

        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_AuthorizedToken_when_AddAlreadyExistentMetadataValue_then_StatusCodeIs422(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataValue metadataValue = metadataValueRepository
                .findAllByOwnerId(user.getId())
                .get(0);
        assertNotNull(metadataValue);

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                user.getId(),
                metadataValue.getRegistry().getId(),
                "value"
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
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
                BusinessExceptions.METADATA_VALUE_ALREADY_EXIST_ERROR.getMessage(),
                errorDTO.getMessage()
        );
        assertEquals(
                BusinessExceptions.METADATA_VALUE_ALREADY_EXIST_ERROR.getStatusCode(),
                errorDTO.getStatus()
        );
    }

    private void given_UnauthorizedToken_when_AddMetadataValue_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        String userToken = tokenService.getTokenFor(user);

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findByName("education")
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );
        String value = "PhD";
        assertTrue(metadataRegistry.getType().isValidValue(value));

        AddMetadataValueRequest body = new AddMetadataValueRequest(
                user.getId(),
                metadataRegistry.getId(),
                value
        );

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<AddMetadataValueRequest> request = new HttpEntity<>(body, requestHeaders);
        final ResponseEntity<ErrorDTO> response = restTemplate.exchange(
                baseUrl + "/metadata-value",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
