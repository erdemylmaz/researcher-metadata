package com.researchecosystems.researchermetadata.model.request;

import com.researchecosystems.researchermetadata.model.enums.MetadataRegistryType;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
public class AddMetadataRegistryRequest {
    @NotNull
    private String name;

    @NotNull
    private MetadataRegistryType type;
}
