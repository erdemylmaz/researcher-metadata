package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import com.researchecosystems.researchermetadata.service.JobApplicationFileService;
import com.researchecosystems.researchermetadata.service.helper.JobApplicationFileCreatorService;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFileInfoMapper;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
public class ReadySendCVState extends JobApplicationState {
    private final User user;
    private final UserJobApplicationInfo userJobApplicationInfo;
    private final FileRepository fileRepository;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final JobApplicationFileCreatorService jobApplicationFileCreatorService;
    private final FileMapper fileMapper;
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

        jobApplicationFileCreatorService.saveFileToSystem(file, fileInfo.getPath());

        JobApplicationFileInfo jobApplicationFileInfo = jobApplicationFileCreatorService.createJobApplicationFileInfo(
                user,
                fileInfo
        );

        userJobApplicationInfo.setJobApplicationStateName(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE
        );
        userJobApplicationInfoRepository.save(userJobApplicationInfo);

        return jobApplicationFileInfoMapper
                .toResponse(
                        jobApplicationFileInfo
                );
    }
}