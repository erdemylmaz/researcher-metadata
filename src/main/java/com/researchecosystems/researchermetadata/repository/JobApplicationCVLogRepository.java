package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationCVLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationCVLogRepository extends JpaRepository<JobApplicationCVLog, String> {
    JobApplicationCVLog findByFileId(String fileId);
}
