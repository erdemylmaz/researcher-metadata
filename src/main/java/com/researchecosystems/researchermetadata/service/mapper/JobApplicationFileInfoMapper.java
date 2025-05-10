package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.JobApplicationCVReview;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationCVReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JobApplicationFileInfoMapper {

    private final JobApplicationCVReviewRepository jobApplicationCVReviewRepository;
    private final UserMapper userMapper;

    public JobApplicationFileInfoResponse toResponse(JobApplicationFileInfo jobApplicationFileInfo) {
        JobApplicationCVReview review = jobApplicationCVReviewRepository
                .findByFileId(
                        jobApplicationFileInfo.getFile().getId()
                );

        return new JobApplicationFileInfoResponse(
                jobApplicationFileInfo.getFile().getId(),
                jobApplicationFileInfo.getFile().getTitle(),
                userMapper.toResponse(
                        jobApplicationFileInfo.getAssociation().getOwner()
                ),
                jobApplicationFileInfo.getAssociation().getType(),
                review.getStatus()
        );
    }
}
