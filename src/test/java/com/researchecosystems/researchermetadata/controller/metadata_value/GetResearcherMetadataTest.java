package com.researchecosystems.researchermetadata.controller.metadata_value;


import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.PaginationConfig;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.ErrorDTO;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import com.researchecosystems.researchermetadata.model.response.PageResponse;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.TokenService;
import com.researchecosystems.researchermetadata.service.mapper.MetadataValueMapper;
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

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetResearcherMetadataTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private MetadataValueRepository metadataValueRepository;
    @Autowired
    private PaginationConfig paginationConfig;
    @Autowired
    private MetadataValueMapper metadataValueMapper;

    @Test
    public void given_EditorToken_when_GetResearcherMetadata_then_StatusCodeIs200() {
        given_FullyAuthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetOwnResearcherMetadata_then_StatusCodeIs200() {
        given_SelfAuthorizedToken_when_GetOwnResearcherMetadata_then_StatusCodeIs200(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_GetResearcherMetadata_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_GetResearcherMetadata_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetResearcherMetadata_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetOtherResearcherMetadata_then_StatusCodeis401() {
        given_SelfAuthorizedToken_when_GetOtherResearcherMetadata_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_EditorToken_when_GetNonExistentResearcherMetadata_then_StatusCodeIs404() {
        given_AuthorizedToken_when_GetNonExistentResearcherMetadata_then_StatusCodeIs404(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetNonExistentResearcherMetadata_then_StatusCodeIs404() {
        given_AuthorizedToken_when_GetNonExistentResearcherMetadata_then_StatusCodeIs404(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_GetResearcherMetadata_then_StatusCodeIs403() {
        // Given
        String researcherId = userRepository
                .findAllByRole(UserRole.RESEARCHER)
                .get(1)
                .getId();
        assertNotNull(researcherId);

        // When
        final HttpEntity<JsonNode> request = new HttpEntity<>(null);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    private void given_FullyAuthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        assertTrue(
                user.getRole().hasPermission(
                        Permission.of(
                                PermissionAction.READ,
                                PermissionResource.METADATA,
                                PermissionScope.ALL
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        String researcherId = userRepository
                .findAllByRole(UserRole.RESEARCHER)
                .get(0)
                .getId();

        Sort.Direction direction = paginationConfig
                .getDefaultSortDirection().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                paginationConfig.getDefaultPageNumber(),
                paginationConfig.getDefaultPageSize(),
                Sort.by(direction, paginationConfig.getDefaultSortBy()));

        Page<MetadataValue> researcherMetadataValues = metadataValueRepository
                .findAllByOwnerId(researcherId, pageable);
        assertNotNull(researcherId);
        assertNotNull(researcherMetadataValues);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<MetadataValueResponse>> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<MetadataValueResponse> metadata = response.getBody();
        assertNotNull(metadata);

        assertEquals(researcherMetadataValues.getTotalElements(), metadata.getTotalElements());
        metadata.getContent().forEach(metadataValue ->
                assertEquals(
                        researcherId,
                        metadataValue.getOwner().getId()
                )
        );
    }

    private void given_SelfAuthorizedToken_when_GetOwnResearcherMetadata_then_StatusCodeIs200(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        assertTrue(
                user.getRole().hasPermission(
                        Permission.of(
                                PermissionAction.READ,
                                PermissionResource.METADATA,
                                PermissionScope.SELF
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        String researcherId = user.getId();

        Sort.Direction direction = paginationConfig
                .getDefaultSortDirection().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                paginationConfig.getDefaultPageNumber(),
                paginationConfig.getDefaultPageSize(),
                Sort.by(direction, paginationConfig.getDefaultSortBy()));

        Page<MetadataValue> researcherMetadataValues = metadataValueRepository
                .findAllByOwnerId(researcherId, pageable);
        assertNotNull(researcherId);
        assertNotNull(researcherMetadataValues);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<PageResponse<MetadataValueResponse>> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        PageResponse<MetadataValueResponse> metadata = response.getBody();
        assertNotNull(metadata);

        assertEquals(researcherMetadataValues.getTotalElements(), metadata.getTotalElements());
        metadata.getContent().forEach(metadataValue ->
                assertEquals(
                        researcherId,
                        metadataValue.getOwner().getId()
                )
        );
    }

    private void given_SelfAuthorizedToken_when_GetOtherResearcherMetadata_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        assertTrue(
                user.getRole().hasPermission(
                        Permission.of(
                                PermissionAction.READ,
                                PermissionResource.METADATA,
                                PermissionScope.SELF
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        String researcherId = userRepository
                .findAllByRole(UserRole.RESEARCHER)
                .stream()
                .filter(checkingUser -> !checkingUser.getEmail().equals(email))
                .collect(Collectors.toList())
                .get(0)
                .getId();
        List<MetadataValue> researcherMetadataValues = metadataValueRepository
                .findAllByOwnerId(researcherId);
        assertNotNull(researcherId);
        assertNotEquals(user.getId(), researcherId);
        assertNotNull(researcherMetadataValues);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<Object> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    private void given_AuthorizedToken_when_GetNonExistentResearcherMetadata_then_StatusCodeIs404(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        assertTrue(
                user.getRole().hasPermission(
                        Permission.of(
                                PermissionAction.READ,
                                PermissionResource.METADATA,
                                PermissionScope.SELF
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        String researcherId = "invalid_researcher_id";

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<ErrorDTO> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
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

    private void given_UnauthorizedToken_when_GetResearcherMetadata_then_StatusCodeIs401(String email) {
        // Given
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException("Invalid Test Data Provided")
                );

        assertFalse(
                user.getRole().hasPermission(
                        Permission.of(
                                PermissionAction.READ,
                                PermissionResource.METADATA,
                                PermissionScope.SELF
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        String researcherId = userRepository
                .findAllByRole(UserRole.RESEARCHER)
                .stream()
                .filter(checkingUser -> !checkingUser.getEmail().equals(email))
                .collect(Collectors.toList())
                .get(0)
                .getId();
        assertNotNull(researcherId);
        assertNotEquals(user.getId(), researcherId);

        // When
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", "Bearer " + userToken);

        final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
        final ResponseEntity<Object> response = getRestTemplate().exchange(
                baseUrl + "/metadata-value/" + researcherId,
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
