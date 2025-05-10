package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationFormLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationFormLogRepository extends JpaRepository<JobApplicationFormLog, String> {
    JobApplicationFormLog findByJobApplicationFormId(String jobApplicationFormId);
}
