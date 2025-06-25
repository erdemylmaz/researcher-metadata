package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.request.ExternalAPIRequest;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExternalAPIMapper {
    private static final String REGISTRY_NAME = "external_api_id";
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final MetadataValueRepository metadataValueRepository;

    public ExternalAPIRequest toRequest(User user) {
        MetadataRegistry registry = metadataRegistryRepository
                .findByName(
                        REGISTRY_NAME
                )
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        MetadataValue value = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        user.getId(),
                        registry.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );

        return new ExternalAPIRequest(
                value.getValue()
        );
    }
}
