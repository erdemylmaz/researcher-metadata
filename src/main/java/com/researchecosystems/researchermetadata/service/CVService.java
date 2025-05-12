package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationCVReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.job_application.state.JobApplicationState;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationCVReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFileInfoMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CVService {
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final AuthenticationService authenticationService;
    private final FileRepository fileRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationFileInfoMapper jobApplicationFileInfoMapper;
    private final JobApplicationCVReviewRepository jobApplicationCVReviewRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public FileResponse upload(MultipartFile file, User user) {
        JobApplicationState userState = jobApplicationStateFactory.createState(user);

        return userState.handleSendCV(file);
    }

    public List<JobApplicationFileInfoResponse> getAll() {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        List<FileAssociation> fileAssociations = fileAssociationRepository
                .findAllByType(
                        FileType.CV
                );
        List<JobApplicationFileInfo> jobApplicationFileInfos = new ArrayList<>();
        for (FileAssociation fileAssociation : fileAssociations) {
            FileInfo fileInfo = fileRepository
                    .findById(
                            fileAssociation.getFileId()
                    )
                    .orElseThrow(
                            () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                    );
            jobApplicationFileInfos.add(
                    new JobApplicationFileInfo(
                            fileInfo,
                            fileAssociation
                    )
            );
        }


        return jobApplicationFileInfos
                .stream()
                .map(jobApplicationFileInfoMapper::toResponse)
                .collect(Collectors.toList());
    }

    public JobApplicationFileInfoResponse getByFileId(String id) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        FileInfo fileInfo = fileRepository
                .findById(id)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );
        FileAssociation association = fileAssociationRepository
                .findByFileId(fileInfo.getId())
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_ASSOCIATED
                );
        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo(
                fileInfo,
                association
        );

        if (!association.getType().equals(FileType.CV)) {
            throw BusinessExceptions.FILE_NOT_FOUND_ERROR;
        }

        if (user.getRole().hasPermission(permission)) {
            return jobApplicationFileInfoMapper
                    .toResponse(jobApplicationFileInfo);
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (!association.getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return jobApplicationFileInfoMapper
                .toResponse(jobApplicationFileInfo);
    }

    public JobApplicationFileInfoResponse reviewCV(String id, ReviewRequest body) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.UPDATE,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        FileInfo fileInfo = fileRepository
                .findById(id)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );
        FileAssociation fileAssociation = fileAssociationRepository
                .findByFileId(
                        fileInfo.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_ASSOCIATED
                );

        if (!fileAssociation.getType().equals(FileType.CV)) {
            throw BusinessExceptions.FILE_NOT_FOUND_ERROR;
        }

        JobApplicationCVReview jobApplicationCVReview = jobApplicationCVReviewRepository
                .findByFileId(fileInfo.getId());

        if (!jobApplicationCVReview.getStatus().equals(
                ReviewStatus.WAITING_FOR_ACCEPTANCE
        )) {
            throw BusinessExceptions.CV_ALREADY_REVIEWED;
        }

        User cvOwner = fileAssociation.getOwner();

        if (!(cvOwner.getJobApplicationStateName().equals(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE
        ) || cvOwner.getJobApplicationStateName().equals(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION
        )
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        if (!body.isAccepted()
                && body.getMessage().isEmpty()) {
            throw BusinessExceptions.INVALID_REVIEW_BODY;
        }

        ReviewStatus status = body.isAccepted()
                ? ReviewStatus.APPROVED
                : ReviewStatus.REJECTED;

        jobApplicationCVReview.setStatus(status);
        jobApplicationCVReview.setMessage(body.getMessage());
        jobApplicationCVReview.setStatusChangeEpoch(System.currentTimeMillis());
        jobApplicationCVReviewRepository.save(jobApplicationCVReview);

        switch (status) {
            case APPROVED:
                cvOwner.setJobApplicationStateName(
                        JobApplicationStateName.COMPLETED
                );
                userService.convertJobApplicantIntoResearcher(cvOwner);
                break;
            case REJECTED:
                if (cvOwner.getJobApplicationStateName().equals(
                        JobApplicationStateName.WAIT_CV_ACCEPTANCE
                )) {
                    cvOwner.setJobApplicationStateName(
                            JobApplicationStateName.CV_REJECTION_COOLDOWN
                    );
                } else {
                    cvOwner.setJobApplicationStateName(
                            JobApplicationStateName.LONG_TERM_REJECTION_COOLDOWN
                    );
                }
                break;
        }

        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo(
                fileInfo,
                fileAssociation
        );

        userRepository.save(cvOwner);

        return jobApplicationFileInfoMapper
                .toResponse(jobApplicationFileInfo);
    }
}
