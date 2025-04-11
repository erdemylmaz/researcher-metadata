package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetadataRegistryRepository extends JpaRepository<MetadataRegistry, String> {
}
