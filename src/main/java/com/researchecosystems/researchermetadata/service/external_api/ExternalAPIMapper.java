package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.request.ExternalAPIRequest;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import org.springframework.stereotype.Service;

@Service
public class ExternalAPIMapper {

    private final MetadataRegistryRepository metadataRegistryRepository;
    private final MetadataValueRepository metadataValueRepository;

    public ExternalAPIMapper(MetadataRegistryRepository metadataRegistryRepository, MetadataValueRepository metadataValueRepository) {
        this.metadataRegistryRepository = metadataRegistryRepository;
        this.metadataValueRepository = metadataValueRepository;
    }

    public ExternalAPIRequest toRequest(User user) {
        MetadataRegistry nameRegistry = metadataRegistryRepository
                .findByName("name")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        MetadataValue nameValue = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        user.getId(),
                        nameRegistry.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );

        return new ExternalAPIRequest(
                nameValue.getValue()
        );
    }
}
