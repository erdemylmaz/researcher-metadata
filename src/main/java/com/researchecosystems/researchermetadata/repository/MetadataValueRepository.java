package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.MetadataValue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataValueRepository extends JpaRepository<MetadataValue, String> {
    List<MetadataValue> findAllByRegistryId(String registryId);

    Page<MetadataValue> findAllByRegistryId(String registryId, Pageable pageable);

    List<MetadataValue> findAllByOwnerId(String ownerId);

    Page<MetadataValue> findAllByOwnerId(String ownerId, Pageable pageable);

    Optional<MetadataValue> findByOwnerIdAndRegistryId(String ownerId, String registryId);

    List<MetadataValue> findAllByRegistryName(String registryName);
}
