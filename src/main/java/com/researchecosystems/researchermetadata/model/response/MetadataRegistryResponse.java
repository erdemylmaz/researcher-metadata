package com.researchecosystems.researchermetadata.model.response;

import com.researchecosystems.researchermetadata.model.enums.MetadataRegistryType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataRegistryResponse {
    private String id;
    private String name;
    private MetadataRegistryType type;
}
