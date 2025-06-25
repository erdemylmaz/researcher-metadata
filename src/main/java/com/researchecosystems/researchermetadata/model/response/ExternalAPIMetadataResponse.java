package com.researchecosystems.researchermetadata.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalAPIMetadataResponse {
    private String researcherExternalId;
    private String citationCount;
    private boolean isPresent;

    public void setIsPresent(boolean isPresent) {
        this.isPresent = isPresent;
    }
}
