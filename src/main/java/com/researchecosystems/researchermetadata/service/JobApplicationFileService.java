package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.job_application.state.JobApplicationState;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.helper.PermissionService;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFileInfoMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class JobApplicationFileService {
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final AuthenticationService authenticationService;
    private final JobApplicationFileInfoMapper jobApplicationFileInfoMapper;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final FileMapper fileMapper;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final PermissionService permissionService;
    private final FileAssociationRepository fileAssociationRepository;

    public FileResponse upload(MultipartFile file, User user) {
        if (!user.getRole().equals(UserRole.JOB_APPLICANT)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        JobApplicationState userState = jobApplicationStateFactory.createState(user);

        JobApplicationFileInfoResponse jobApplicationFileInfoResponse = userState.handleSendCV(file);
        return fileMapper.toResponse(
                jobApplicationFileInfoResponse
        );
    }

    public List<JobApplicationFileInfoResponse> getAll() {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Optional<PermissionScope> grantedAccessScope = permissionService.getScopeAccess(
                PermissionAction.READ,
                PermissionResource.CV,
                user
        );

        if(!grantedAccessScope.isPresent()) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (grantedAccessScope.get().equals(PermissionScope.ALL)) {
            return jobApplicationFileInfoRepository
                    .findAll()
                    .stream()
                    .map(jobApplicationFileInfoMapper::toResponse)
                    .collect(Collectors.toList());
        }

        return jobApplicationFileInfoRepository
                .findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(
                        user.getId()
                )
                .stream()
                .map(jobApplicationFileInfoMapper::toResponse)
                .collect(Collectors.toList());
    }

    public JobApplicationFileInfoResponse getByFileId(String jobApplicationFileId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        JobApplicationFileInfo jobApplicationFileInfo = jobApplicationFileInfoRepository
                .findById(
                        jobApplicationFileId
                )
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );

        Optional<PermissionScope> grantedAccessScope = permissionService.getScopeAccess(
                PermissionAction.READ,
                PermissionResource.CV,
                user
        );

        if(!grantedAccessScope.isPresent()) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (grantedAccessScope.get().equals(PermissionScope.ALL)) {
            return jobApplicationFileInfoMapper
                    .toResponse(jobApplicationFileInfo);
        }

        if (!jobApplicationFileInfo.getFileAssociation().getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return jobApplicationFileInfoMapper
                .toResponse(jobApplicationFileInfo);
    }

    public JobApplicationFileInfoResponse reviewJobApplicationFileById(String jobApplicationFileInfoId, ReviewRequest body) {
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

        JobApplicationFileInfo jobApplicationFileInfo = jobApplicationFileInfoRepository
                .findById(
                        jobApplicationFileInfoId
                )
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );

        JobApplicationFileReview review = jobApplicationFileReviewRepository
                .findByJobApplicationFileInfoId(
                        jobApplicationFileInfo.getId()
                );

        if (!review.getStatus().equals(
                ReviewStatus.WAITING_FOR_ACCEPTANCE
        )) {
            throw BusinessExceptions.CV_ALREADY_REVIEWED;
        }

        User cvOwner = jobApplicationFileInfo.getFileAssociation().getOwner();
        UserJobApplicationInfo cvOwnerJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(cvOwner.getId());

        if (!(cvOwnerJobApplicationInfo.getJobApplicationStateName().equals(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE
        ) || cvOwnerJobApplicationInfo.getJobApplicationStateName().equals(
                JobApplicationStateName.WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION
        )
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        if (!body.isAccepted()
                && (body.getMessage() == null || body.getMessage().isEmpty())) {
            throw BusinessExceptions.INVALID_REVIEW_BODY;
        }

        ReviewStatus status = body.isAccepted()
                ? ReviewStatus.APPROVED
                : ReviewStatus.REJECTED;

        review.setStatus(status);
        review.setMessage(body.getMessage());
        review.setStatusChangeEpoch(System.currentTimeMillis());
        jobApplicationFileReviewRepository.save(review);

        switch (status) {
            case APPROVED:
                cvOwnerJobApplicationInfo.setJobApplicationStateName(
                        JobApplicationStateName.COMPLETED
                );
                userService.convertJobApplicantIntoResearcher(cvOwner);
                break;
            case REJECTED:
                if (cvOwnerJobApplicationInfo.getJobApplicationStateName().equals(
                        JobApplicationStateName.WAIT_CV_ACCEPTANCE
                )) {
                    cvOwnerJobApplicationInfo.setJobApplicationStateName(
                            JobApplicationStateName.CV_REJECTION_COOLDOWN
                    );
                } else {
                    cvOwnerJobApplicationInfo.setJobApplicationStateName(
                            JobApplicationStateName.LONG_TERM_REJECTION_COOLDOWN
                    );
                }
                cvOwnerJobApplicationInfo.setLastRejectionTime(System.currentTimeMillis());
                cvOwnerJobApplicationInfo.setLastRejectionType("JobApplicationFile");
                cvOwnerJobApplicationInfo.setRejectionReason(body.getMessage());
                break;
        }
        userRepository.save(cvOwner);
        userJobApplicationInfoRepository.save(cvOwnerJobApplicationInfo);

        return jobApplicationFileInfoMapper
                .toResponse(jobApplicationFileInfo);
    }

    public JobApplicationFileInfo createJobApplicationFileInfo(User user, FileInfo fileInfo) {
        FileAssociation fileAssociation = new FileAssociation();
        fileAssociation.setFileInfo(fileInfo);
        fileAssociation.setType(FileType.CV);
        fileAssociation.setOwner(user);
        fileAssociationRepository.save(fileAssociation);

        JobApplicationFileInfo jobApplicationFileInfo = new JobApplicationFileInfo();
        jobApplicationFileInfo.setFileInfo(fileInfo);
        jobApplicationFileInfo.setFileAssociation(fileAssociation);
        jobApplicationFileInfoRepository.save(jobApplicationFileInfo);


        JobApplicationFileReview review = new JobApplicationFileReview();
        review.setJobApplicationFileInfo(jobApplicationFileInfo);
        review.setStatus(ReviewStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationFileReviewRepository.save(review);

        return jobApplicationFileInfo;
    }

    public void saveFileToSystem(MultipartFile file, String path) {
        try {
            Path destination = Paths.get(path);
            Files.createDirectories(destination.getParent());

            Files.copy(
                    file.getInputStream(),
                    destination
            );
        } catch (IOException e) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }
    }
}
