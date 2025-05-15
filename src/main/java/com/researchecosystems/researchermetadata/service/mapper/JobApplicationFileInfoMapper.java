package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JobApplicationFileInfoMapper {

    private final UserMapper userMapper;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;

    public JobApplicationFileInfoResponse toResponse(JobApplicationFileInfo jobApplicationFileInfo) {
        return new JobApplicationFileInfoResponse(
                jobApplicationFileInfo.getId(),
                jobApplicationFileInfo.getFileInfo().getId(),
                jobApplicationFileInfo.getFileInfo().getTitle(),
                jobApplicationFileInfo.getFileInfo().getSize(),
                userMapper.toResponse(
                        jobApplicationFileInfo.getFileAssociation().getOwner()
                ),
                jobApplicationFileInfo.getFileAssociation().getType(),
                jobApplicationFileReviewRepository
                        .findByJobApplicationFileInfoId(
                                jobApplicationFileInfo.getId()
                        )
                        .getStatus()
        );
    }
}
