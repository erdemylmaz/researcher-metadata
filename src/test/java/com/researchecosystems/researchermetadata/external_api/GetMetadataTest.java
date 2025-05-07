package com.researchecosystems.researchermetadata.external_api;

import com.researchecosystems.researchermetadata.BaseIntegrationTest;
import com.researchecosystems.researchermetadata.config.ExternalAPIConfig;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.request.ExternalAPIRequest;
import com.researchecosystems.researchermetadata.model.response.ExternalAPIMetadataResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.external_api.ExternalAPIDBService;
import com.researchecosystems.researchermetadata.service.external_api.ExternalAPIMapper;
import com.researchecosystems.researchermetadata.service.external_api.ExternalAPIParserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
public class GetMetadataTest extends BaseIntegrationTest {
    @Value("${external-api.response-registry-name}")
    private String responseRegistryName;

    @Autowired
    private MetadataRegistryRepository metadataRegistryRepository;
    @Autowired
    private ExternalAPIConfig externalAPIConfig;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MetadataValueRepository metadataValueRepository;
    @Autowired
    private ExternalAPIMapper externalAPIMapper;
    @Autowired
    private ExternalAPIParserService externalAPIParserService;
    @Autowired
    private ExternalAPIDBService externalAPIDBService;

    @Test
    public void given_Researcher_when_GetMetadataOfResearcherNonExistentMetadataValue_then_StatusCodeIs200_and_Created() {
        // Given
        String nonExistentMetadataValueResearcherEmail = "researcher003@researcher.com";

        User researcher = userRepository
                .findByEmail(nonExistentMetadataValueResearcherEmail)
                .orElseThrow(
                        () -> BusinessExceptions.USER_NOT_FOUND
                );

        MetadataRegistry registry = metadataRegistryRepository
                .findByName(
                        responseRegistryName
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid test data provided for 'getMetadataOfResearcherNonExistentMetadataValue'")
                );

        Optional<MetadataValue> metadataValueOptional = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        researcher.getId(),
                        registry.getId()
                );
        assertFalse(metadataValueOptional.isPresent());

        ExternalAPIRequest body = externalAPIMapper.toRequest(researcher);

        // When
        final HttpEntity<ExternalAPIRequest> request = new HttpEntity<>(body);
        final ResponseEntity<ExternalAPIMetadataResponse> response = getRestTemplate().exchange(
                externalAPIConfig.getURL(),
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ExternalAPIMetadataResponse externalAPIMetadataResponse = response.getBody();
        assertNotNull(externalAPIMetadataResponse);
        assertTrue(externalAPIMetadataResponse.isPresent());

        MetadataValue metadataValue = externalAPIParserService
                .parseExternalAPIResponse(externalAPIMetadataResponse);
        metadataValue.setOwner(researcher);

        externalAPIDBService.saveMetadataValue(metadataValue);

        MetadataValue newMetadataValue = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        researcher.getId(),
                        registry.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );
        assertNotNull(newMetadataValue);
    }

    @Test
    public void given_Researcher_when_GetMetadataOfResearcherAlreadyExistentMetadataValue_then_StatusCodeIs200_and_Updated() {
        // Given
        String alreadyExistentMetadataValueResearcherEmail = "researcher001@researcher.com";

        User researcher = userRepository
                .findByEmail(alreadyExistentMetadataValueResearcherEmail)
                .orElseThrow(
                        () -> BusinessExceptions.USER_NOT_FOUND
                );

        MetadataRegistry registry = metadataRegistryRepository
                .findByName(
                        responseRegistryName
                )
                .orElseThrow(
                        () -> new RuntimeException("Invalid test data provided for 'getMetadataOfResearcherAlreadyExistentMetadataValue'")
                );

        Optional<MetadataValue> metadataValueOptional = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        researcher.getId(),
                        registry.getId()
                );
        assertTrue(metadataValueOptional.isPresent());

        ExternalAPIRequest body = externalAPIMapper.toRequest(researcher);

        // When
        final HttpEntity<ExternalAPIRequest> request = new HttpEntity<>(body);
        final ResponseEntity<ExternalAPIMetadataResponse> response = getRestTemplate().exchange(
                externalAPIConfig.getURL(),
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ExternalAPIMetadataResponse externalAPIMetadataResponse = response.getBody();
        assertNotNull(externalAPIMetadataResponse);
        assertTrue(externalAPIMetadataResponse.isPresent());

        MetadataValue metadataValue = externalAPIParserService
                .parseExternalAPIResponse(externalAPIMetadataResponse);
        metadataValue.setOwner(researcher);

        externalAPIDBService.saveMetadataValue(metadataValue);

        MetadataValue updatedMetadataValue = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        researcher.getId(),
                        registry.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );
        assertNotNull(updatedMetadataValue);

        assertEquals(
                metadataValueOptional.get().getId(),
                updatedMetadataValue.getId()
        );
    }

    @Test
    public void given_Researcher_when_GetMetadataOfNonExistingResearcher_then_StatusCodeIs200_and_NothingHappens() {
        // Given
        ExternalAPIRequest body = new ExternalAPIRequest(
                "non_existent_name"
        );

        System.out.println(externalAPIConfig.getURL());

        // When
        final HttpEntity<ExternalAPIRequest> request = new HttpEntity<>(body);
        final ResponseEntity<ExternalAPIMetadataResponse> response = getRestTemplate().exchange(
                externalAPIConfig.getURL(),
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<>() {
                }
        );

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());

        ExternalAPIMetadataResponse externalAPIMetadataResponse = response.getBody();
        assertNotNull(externalAPIMetadataResponse);

        assertFalse(externalAPIMetadataResponse.isPresent());
    }
}
