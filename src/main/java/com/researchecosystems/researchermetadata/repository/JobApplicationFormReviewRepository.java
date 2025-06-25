package com.researchecosystems.researchermetadata.repository;

import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobApplicationFormReviewRepository extends JpaRepository<JobApplicationFormReview, String> {
    Optional<JobApplicationFormReview> findByJobApplicationFormId(String jobApplicationFormId);

    JobApplicationFormReview findFirstByStatusOrderByCreatedDateDesc(ReviewStatus status);
}
