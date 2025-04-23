package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.response.ExternalAPIResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExternalAPIParserService {

    private final MetadataRegistryRepository metadataRegistryRepository;

    public MetadataValue parseExternalAPIResponse(ExternalAPIResponse response) {
        MetadataRegistry nameRegistry = metadataRegistryRepository
                .findByName("citation_count")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        if (!nameRegistry.getType().isValidValue(response.getCitationCount())) {
            throw BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR;
        }

        MetadataValue metadataValue = new MetadataValue();
        metadataValue.setRegistry(nameRegistry);
        metadataValue.setValue(
                response.getCitationCount()
        );

        return metadataValue;
    }
}
