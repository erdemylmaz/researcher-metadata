package com.researchecosystems.researchermetadata.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExternalAPIRequest {
    private String researcherExternalId;
}
