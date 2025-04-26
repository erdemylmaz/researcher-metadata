package com.researchecosystems.researchermetadata.model.response;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataValueResponse {
    private String id;
    private UserResponse owner;
    private MetadataRegistry registry;
    private String value;
}
