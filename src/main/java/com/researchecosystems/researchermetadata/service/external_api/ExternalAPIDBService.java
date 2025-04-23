package com.researchecosystems.researchermetadata.service.external_api;

import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ExternalAPIDBService {
    private final MetadataValueRepository metadataValueRepository;

    public void saveMetadataValue(MetadataValue metadataValue) {
        Optional<MetadataValue> alreadyExistentMetadataValue = metadataValueRepository
                .findByOwnerIdAndRegistryId(
                        metadataValue.getOwner().getId(),
                        metadataValue.getRegistry().getId()
                );
        if (alreadyExistentMetadataValue.isPresent()) {
            MetadataValue existingMetadataValue = alreadyExistentMetadataValue.get();
            existingMetadataValue.setValue(metadataValue.getValue());

            metadataValueRepository.save(existingMetadataValue);
        } else {
            metadataValueRepository.save(metadataValue);
        }
    }
}
