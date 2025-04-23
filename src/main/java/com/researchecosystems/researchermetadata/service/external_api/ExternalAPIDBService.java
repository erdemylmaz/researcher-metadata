package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ExternalAPIDBService {
    private final MetadataValueRepository metadataValueRepository;

    public void saveMetadataValue(MetadataValue metadataValue) {
        metadataValueRepository.save(metadataValue);
    }
}
