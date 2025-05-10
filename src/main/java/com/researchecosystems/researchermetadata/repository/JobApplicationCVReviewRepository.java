package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationCVReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationCVReviewRepository extends JpaRepository<JobApplicationCVReview, String> {
    JobApplicationCVReview findByFileId(String fileId);
}
