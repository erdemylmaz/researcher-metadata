package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.MetadataValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetadataValueRepository extends JpaRepository<MetadataValue, String> {
    List<MetadataValue> findAllByRegistryId(String registryId);

    List<MetadataValue> findAllByOwnerId(String ownerId);
}
