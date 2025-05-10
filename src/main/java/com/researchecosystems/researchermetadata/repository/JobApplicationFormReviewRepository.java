package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationFormLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobApplicationFormLogRepository extends JpaRepository<JobApplicationFormLog, String> {
    Optional<JobApplicationFormLog> findByJobApplicationFormId(String jobApplicationFormId);
}
