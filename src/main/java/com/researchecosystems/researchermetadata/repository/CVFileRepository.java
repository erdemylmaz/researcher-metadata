package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.CVFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CVFileRepository extends JpaRepository<CVFile, String> {
    List<CVFile> findAllByOwnerId(String ownerId);
}
