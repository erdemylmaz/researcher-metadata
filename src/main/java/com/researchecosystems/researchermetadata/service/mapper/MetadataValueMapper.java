package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import org.springframework.stereotype.Service;

@Service
public class MetadataValueMapper {

    private final UserMapper userMapper;

    public MetadataValueMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public MetadataValue toEntity(String value, User owner, MetadataRegistry registry) {
        if (!registry.getType().isValidValue(value)) {
            throw BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR;
        }

        return new MetadataValue(
                owner,
                registry,
                value
        );
    }

    public MetadataValue toEntity(AddMetadataValueRequest request, User owner, MetadataRegistry registry) {
        return this.toEntity(request.getValue(), owner, registry);
    }

    public MetadataValueResponse toResponse(MetadataValue metadataValue) {
        return new MetadataValueResponse(
                metadataValue.getId(),
                userMapper.toResponse(
                        metadataValue.getOwner()
                ),
                metadataValue.getRegistry(),
                metadataValue.getValue()
        );
    }
}
