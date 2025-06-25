package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationFileReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationFileReviewRepository extends JpaRepository<JobApplicationFileReview, String> {
    JobApplicationFileReview findByJobApplicationFileInfoId(String fileId);
}
