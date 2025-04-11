package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import org.springframework.stereotype.Service;

@Service
public class MetadataRegistryMapper {

    public MetadataRegistry toEntity(AddMetadataRegistryRequest request) {
        return new MetadataRegistry(
                request.getName(),
                request.getType()
        );
    }

    public MetadataRegistryResponse toResponse(MetadataRegistry metadataRegistry) {
        return new MetadataRegistryResponse(
                metadataRegistry.getId(),
                metadataRegistry.getName(),
                metadataRegistry.getType()
        );
    }
}
