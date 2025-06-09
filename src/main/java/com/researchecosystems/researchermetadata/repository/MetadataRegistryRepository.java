package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetadataRegistryRepository extends JpaRepository<MetadataRegistry, String> {
    Optional<MetadataRegistry> findByName(String name);

    MetadataRegistry findFirstByNameNot(String name);
}
