package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileAssociationRepository extends JpaRepository<FileAssociation, String> {
    List<FileAssociation> findAllByOwnerId(String ownerId);

    Page<FileAssociation> findAllByOwnerId(String ownerId, Pageable pageable);

    Optional<FileAssociation> findByFileInfoId(String fileId);

    List<FileAssociation> findAllByType(FileType fileType);
}
