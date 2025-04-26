package com.researchecosystems.researchermetadata.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddMetadataValueRequest {
    private String ownerId;
    private String registryId;
    private String value;
}
