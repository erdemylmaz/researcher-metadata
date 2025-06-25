package com.researchecosystems.researchermetadata.controller.metadata_value;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.PaginationConfig;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import com.researchecosystems.researchermetadata.model.response.PageResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(SpringExtension.class)
public class GetResearcherMetadataFilteredByRegistryIdTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private MetadataValueRepository metadataValueRepository;
    @Autowired
    private MetadataRegistryRepository metadataRegistryRepository;
    @Autowired
    private PaginationConfig paginationConfig;

    @Test
    public void given_EditorToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs200() {
        given_AuthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs200(
                "editor001@researcher.com"
        );
    }

    @Test
    public void given_AdminToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401(
                "admin001@researcher.com"
        );
    }

    @Test
    public void given_HRSpecialistToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401(
                "hr_specialist001@researcher.com"
        );
    }

    @Test
    public void given_JobApplicantToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401(
                "job_applicant001@researcher.com"
        );
    }

    @Test
    public void given_ResearcherToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401() {
        given_UnauthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401(
                "researcher001@researcher.com"
        );
    }

    @Test
    public void given_NoToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs403() {
        // Given
        List<MetadataRegistry> registries = metadataRegistryRepository
                .findAll();

        for (MetadataRegistry registry : registries) {
            // When
            final HttpEntity<JsonNode> request = new HttpEntity<>(null);
            final ResponseEntity<Object> response = getRestTemplate().exchange(
                    baseUrl + "/metadata-value/filter/registry/" + registry.getId(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        }
    }

    private void given_AuthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs200(String email) {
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

        Sort.Direction direction = paginationConfig
                .getDefaultSortDirection().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                paginationConfig.getDefaultPageNumber(),
                paginationConfig.getDefaultPageSize(),
                Sort.by(direction, paginationConfig.getDefaultSortBy()));

        Page<MetadataRegistry> registries = metadataRegistryRepository.findAll(pageable);

        for (MetadataRegistry registry : registries.getContent()) {
            Page<MetadataValue> values = metadataValueRepository
                    .findAllByRegistryId(
                            registry.getId(),
                            pageable
                    );
            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<PageResponse<MetadataValueResponse>> response = getRestTemplate().exchange(
                    baseUrl + "/metadata-value/filter/registry/" + registry.getId(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.OK, response.getStatusCode());

            PageResponse<MetadataValueResponse> metadata = response.getBody();
            assertNotNull(metadata);

            assertEquals(
                    values.getTotalElements(),
                    metadata.getTotalElements()
            );
            metadata.getContent().forEach(
                    metadataValue -> assertEquals(
                            registry.getId(),
                            metadataValue.getRegistry().getId()
                    )
            );
        }
    }

    private void given_UnauthorizedToken_when_GetResearcherMetadataFilteredByRegistryId_then_StatusCodeIs401(String email) {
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
                                PermissionScope.ALL
                        )
                )
        );

        String userToken = tokenService.getTokenFor(user);

        List<MetadataRegistry> registries = metadataRegistryRepository
                .findAll();

        for (MetadataRegistry registry : registries) {
            // When
            HttpHeaders requestHeaders = new HttpHeaders();
            requestHeaders.add("Authorization", "Bearer " + userToken);

            final HttpEntity<JsonNode> request = new HttpEntity<>(null, requestHeaders);
            final ResponseEntity<Object> response = getRestTemplate().exchange(
                    baseUrl + "/metadata-value/filter/registry/" + registry.getId(),
                    HttpMethod.GET,
                    request,
                    new ParameterizedTypeReference<>() {
                    }
            );

            // Then
            assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        }
    }
}
