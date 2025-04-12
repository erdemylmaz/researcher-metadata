package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.MetadataValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataValueRepository extends JpaRepository<MetadataValue, String> {
    List<MetadataValue> findAllByRegistryId(String registryId);

    List<MetadataValue> findAllByOwnerId(String ownerId);

    Optional<MetadataValue> findByOwnerIdAndRegistryId(String ownerId, String registryId);

    List<MetadataValue> findAllByRegistryName(String registryName);
}
