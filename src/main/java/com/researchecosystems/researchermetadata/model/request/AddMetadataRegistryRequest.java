package com.researchecosystems.researchermetadata.model.request;

import com.researchecosystems.researchermetadata.model.enums.MetadataRegistryType;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AddMetadataRegistryRequest {
    @NotNull
    private String name;

    @NotNull
    private MetadataRegistryType type;
}
