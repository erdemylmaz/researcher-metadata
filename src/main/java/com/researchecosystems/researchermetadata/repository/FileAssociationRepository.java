package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileAssociationRepository extends JpaRepository<FileAssociation, String> {
    FileAssociation findByFileId(String fileId);
}
