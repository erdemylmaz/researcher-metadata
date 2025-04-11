package com.researchecosystems.researchermetadata.model.request;

import lombok.Data;

@Data
public class AddMetadataValueRequest {
    private String ownerId;
    private String registryId;
    private String value;
}
