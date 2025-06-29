package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JobApplicationFileInfoMapper {
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;
    private final FileMapper fileMapper;

    public JobApplicationFileInfoResponse toResponse(JobApplicationFileInfo jobApplicationFileInfo) {
        FileResponse fileResponse = fileMapper
                .toResponse(
                        jobApplicationFileInfo.getFileInfo()
                );
        return new JobApplicationFileInfoResponse(
                jobApplicationFileInfo.getId(),
                fileResponse,
                jobApplicationFileReviewRepository
                        .findByJobApplicationFileInfoId(
                                jobApplicationFileInfo.getId()
                        )
                        .getStatus()
        );
    }
}
