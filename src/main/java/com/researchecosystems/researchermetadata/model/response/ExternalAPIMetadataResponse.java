package com.researchecosystems.researchermetadata.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalAPIMetadataResponse {
    private String researcherExternalId;
    private String citationCount;
    private boolean isPresent;
}
