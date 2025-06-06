package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobApplicationFileInfoRepository extends JpaRepository<JobApplicationFileInfo, String> {
    List<JobApplicationFileInfo> findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(String ownerId);

    Page<JobApplicationFileInfo> findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(String ownerId, Pageable pageable);
}
