package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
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
import com.researchecosystems.researchermetadata.repository.JobApplicationFileInfoRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.PermissionService;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFileInfoMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    public Page<JobApplicationFileInfoResponse> getAll(Pageable pageable) {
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

        if (!grantedAccessScope.isPresent()) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (grantedAccessScope.get().equals(PermissionScope.ALL)) {
            Page<JobApplicationFileInfo> fileInfoPage = jobApplicationFileInfoRepository.findAll(pageable);
            List<JobApplicationFileInfoResponse> fileInfoResponses = fileInfoPage
                    .getContent()
                    .stream()
                    .map(jobApplicationFileInfoMapper::toResponse)
                    .collect(Collectors.toList());

            return new PageImpl<>(fileInfoResponses, pageable, fileInfoPage.getTotalElements());
        }

        Page<JobApplicationFileInfo> fileInfoPage = jobApplicationFileInfoRepository.findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(user.getId(), pageable);
        List<JobApplicationFileInfoResponse> fileInfoResponses = fileInfoPage
                .getContent()
                .stream()
                .map(jobApplicationFileInfoMapper::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(fileInfoResponses, pageable, fileInfoPage.getTotalElements());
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

        if (!grantedAccessScope.isPresent()) {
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

        updateFileReviewWithBody(review, body);
        jobApplicationFileReviewRepository.save(review);

        switch (review.getStatus()) {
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

    private void updateFileReviewWithBody(JobApplicationFileReview review, ReviewRequest body) {
        ReviewStatus status = body.isAccepted()
                ? ReviewStatus.APPROVED
                : ReviewStatus.REJECTED;

        review.setStatus(status);
        review.setMessage(body.getMessage());
        review.setStatusChangeEpoch(System.currentTimeMillis());
    }
}
