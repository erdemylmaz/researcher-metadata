package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobApplicationFormRepository extends JpaRepository<JobApplicationForm, String> {
    List<JobApplicationForm> findAllByOwnerIdOrderByCreatedDateDesc(String ownerId);

    Page<JobApplicationForm> findAllByOwnerIdOrderByCreatedDateDesc(String ownerId, Pageable pageable);
}
