package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessException;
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
    private final FileMapper fileMapper;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final JobApplicationFileInfoMapper jobApplicationFileInfoMapper;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_FORM_SEND_COMPLETED_FORM_STAGE;
        exception.setMessage(
                "You can't send form now. Because you already completed FORM stage."
        );

        throw exception;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        FileInfo fileInfo = fileMapper
                .toEntity(file);

        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        try {
            Path destination = Paths.get(fileInfo.getPath());
            Files.createDirectories(destination.getParent());

            Files.copy(
                    file.getInputStream(),
                    destination
            );
        } catch (IOException e) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        fileInfo = fileRepository.save(fileInfo);
        FileAssociation fileAssociation = new FileAssociation();
        fileAssociation.setFileInfo(fileInfo);
        fileAssociation.setType(FileType.CV);
        fileAssociation.setOwner(user);
        fileAssociationRepository.save(fileAssociation);

        user.setJobApplicationStateName(
                JobApplicationStateName.CV_REJECTION_COOLDOWN
        );
        userRepository.save(user);

        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo();
        jobApplicationFileInfo.setFileInfo(fileInfo);
        jobApplicationFileInfo.setFileAssociation(fileAssociation);
        jobApplicationFileInfoRepository.save(jobApplicationFileInfo);

        JobApplicationFileReview review = new JobApplicationFileReview();
        review.setJobApplicationFileInfo(jobApplicationFileInfo);
        review.setStatus(ReviewStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationFileReviewRepository.save(review);

        return jobApplicationFileInfoMapper
                .toResponse(
                        jobApplicationFileInfo
                );
    }
}
