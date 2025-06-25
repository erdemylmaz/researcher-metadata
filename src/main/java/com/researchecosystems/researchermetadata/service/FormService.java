package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.ReviewRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import com.researchecosystems.researchermetadata.service.helper.PermissionService;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFormMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FormService {
    private final AuthenticationService authenticationService;
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final JobApplicationFormMapper jobApplicationFormMapper;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final PermissionService permissionService;

    public JobApplicationFormResponse submitForm(JobApplicationFormRequest formRequest) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        return jobApplicationStateFactory
                .createState(user)
                .handleSendForm(formRequest);
    }

    public Page<JobApplicationFormResponse> getAll(Pageable pageable) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Optional<PermissionScope> grantedAccessScope = permissionService.getScopeAccess(
                PermissionAction.READ,
                PermissionResource.FORM,
                user
        );

        if (!grantedAccessScope.isPresent()) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (grantedAccessScope.get().equals(PermissionScope.ALL)) {
            Page<JobApplicationForm> formPage = jobApplicationFormRepository.findAll(pageable);
            List<JobApplicationFormResponse> formResponses = formPage
                    .getContent()
                    .stream()
                    .map(jobApplicationFormMapper::toResponse)
                    .collect(Collectors.toList());

            return new PageImpl<>(formResponses, pageable, formPage.getTotalElements());
        }

        Page<JobApplicationForm> formPage = jobApplicationFormRepository.findAllByOwnerIdOrderByCreatedDateDesc(user.getId(), pageable);
        List<JobApplicationFormResponse> formResponses = formPage
                .getContent()
                .stream()
                .map(jobApplicationFormMapper::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(formResponses, pageable, formPage.getTotalElements());
    }

    public JobApplicationFormResponse getFormById(String formId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Optional<PermissionScope> grantedAccessScope = permissionService.getScopeAccess(
                PermissionAction.READ,
                PermissionResource.FORM,
                user
        );

        if (!grantedAccessScope.isPresent()) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (grantedAccessScope.get().equals(PermissionScope.ALL)) {
            return jobApplicationFormMapper
                    .toResponse(
                            jobApplicationFormRepository
                                    .findById(formId)
                                    .orElseThrow(
                                            () -> BusinessExceptions.JOB_APPLICATION_FORM_NOT_FOUND
                                    )
                    );
        }

        JobApplicationForm form = jobApplicationFormRepository
                .findById(formId)
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_NOT_FOUND
                );

        if (!form.getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return jobApplicationFormMapper.toResponse(form);
    }

    public JobApplicationFormResponse reviewForm(String formId, ReviewRequest body) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.UPDATE,
                PermissionResource.FORM,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        JobApplicationForm form = jobApplicationFormRepository
                .findById(formId)
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_NOT_FOUND
                );
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        form.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_REVIEW_NOT_FOUND
                );

        if (!review.getStatus().equals(ReviewStatus.WAITING_FOR_ACCEPTANCE)) {
            throw BusinessExceptions.JOB_APPLICATION_FORM_ALREADY_REVIEWED;
        }

        User formOwner = form.getOwner();
        UserJobApplicationInfo formOwnerJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(formOwner.getId());

        if (!formOwnerJobApplicationInfo.getJobApplicationStateName().equals(
                JobApplicationStateName.WAIT_FORM_ACCEPTANCE
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        if (!body.isAccepted()
                && (body.getMessage() == null || body.getMessage().isEmpty())) {
            throw BusinessExceptions.INVALID_REVIEW_BODY;
        }

        updateFormReviewWithBody(review, body);
        jobApplicationFormReviewRepository.save(review);

        switch (review.getStatus()) {
            case APPROVED:
                formOwnerJobApplicationInfo.setJobApplicationStateName(JobApplicationStateName.READY_SEND_CV);
                break;
            case REJECTED:
                formOwnerJobApplicationInfo.setJobApplicationStateName(JobApplicationStateName.LONG_TERM_REJECTION_COOLDOWN);
                formOwnerJobApplicationInfo.setLastRejectionTime(System.currentTimeMillis());
                formOwnerJobApplicationInfo.setLastRejectionType("Form");
                formOwnerJobApplicationInfo.setRejectionReason(body.getMessage());
                break;
        }

        userJobApplicationInfoRepository.save(formOwnerJobApplicationInfo);

        return jobApplicationFormMapper.toResponse(form);
    }

    private void updateFormReviewWithBody(JobApplicationFormReview review, ReviewRequest body) {
        ReviewStatus status = body.isAccepted()
                ? ReviewStatus.APPROVED
                : ReviewStatus.REJECTED;

        review.setStatus(status);
        review.setMessage(body.getMessage());
        review.setStatusChangeEpoch(System.currentTimeMillis());
    }
}
