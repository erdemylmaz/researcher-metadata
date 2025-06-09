package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.JobApplicationFileService;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFileInfoMapper;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@AllArgsConstructor
public class ReadySendCVAfterFirstRejectionState extends JobApplicationState {
    private final User user;
    private final UserJobApplicationInfo userJobApplicationInfo;
    private final FileMapper fileMapper;
    private final FileRepository fileRepository;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final JobApplicationFileService jobApplicationFileService;
    private final JobApplicationFileInfoMapper jobApplicationFileInfoMapper;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND_COMPLETED_FORM_STAGE;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        FileInfo fileInfo = fileMapper
                .toEntity(file);
        fileInfo = fileRepository.save(fileInfo);

        jobApplicationFileService.saveFileToSystem(file, fileInfo.getPath());

        JobApplicationFileInfo jobApplicationFileInfo = jobApplicationFileService.createJobApplicationFileInfo(
                user,
                fileInfo
        );

        userJobApplicationInfo.setJobApplicationStateName(
                JobApplicationStateName.CV_REJECTION_COOLDOWN
        );
        userJobApplicationInfoRepository.save(userJobApplicationInfo);

        return jobApplicationFileInfoMapper
                .toResponse(
                        jobApplicationFileInfo
                );
    }
}
