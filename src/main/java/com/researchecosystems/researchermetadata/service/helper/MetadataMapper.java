package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.Metadata;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MetadataMapper {

    public Metadata toEntity(List<MetadataValue> values) {
        return new Metadata(
                values
        );
    }
}
