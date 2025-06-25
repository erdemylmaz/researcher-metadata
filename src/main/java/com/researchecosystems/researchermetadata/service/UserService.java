package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.exception.CooldownExceptions;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.JobApplicantUserResponse;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.mapper.MetadataValueMapper;
import com.researchecosystems.researchermetadata.service.mapper.UserMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService {
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;
    private final MetadataValueMapper metadataValueMapper;
    private final MetadataValueRepository metadataValueRepository;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final JobApplicationConfig jobApplicationConfig;

    public UserResponse getUser(String userId) {
        User currentUser = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        User user = userRepository
                .findById(userId)
                .orElseThrow(
                        () -> BusinessExceptions.USER_NOT_FOUND
                );

        if (currentUser.getId().equals(user.getId())) {
            Permission permission = Permission.of(
                    PermissionAction.READ,
                    PermissionResource.USER,
                    PermissionScope.SELF
            );
            if (!currentUser.getRole().hasPermission(permission)) {
                throw BusinessExceptions.UNAUTHORIZED;
            }

            return userMapper
                    .toResponse(user);
        }

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.USER,
                user.getRole()
        );

        if (!currentUser.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return userMapper
                .toResponse(user);
    }

    public UserResponse getCurrentUser() {
        User currentUser = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.USER,
                PermissionScope.SELF
        );

        if (!currentUser.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return userMapper
                .toResponse(currentUser);
    }

    public JobApplicantUserResponse getJobApplicantStateInfo() {
        User currentUser = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        if(!currentUser.getRole().equals(UserRole.JOB_APPLICANT)) {
            throw BusinessExceptions.INCOMPATIBLE_USER_ROLE;
        }

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.USER,
                PermissionScope.SELF
        );

        if (!currentUser.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }


        updateJobApplicantState(currentUser);

        return userMapper
                .toJobApplicantUserResponse(
                        currentUser
                );
    }

    public void convertJobApplicantIntoResearcher(User jobApplicant) {
        if (!jobApplicant.getRole().equals(UserRole.JOB_APPLICANT)) {
            throw BusinessExceptions.INCOMPATIBLE_USER_ROLE;
        }

        JobApplicationForm latestSentForm = jobApplicationFormRepository
                .findAllByOwnerIdOrderByCreatedDateDesc(
                        jobApplicant.getId()
                )
                .get(0);
        if (latestSentForm == null) {
            throw BusinessExceptions.JOB_APPLICATION_FORM_NOT_FOUND;
        }
        JobApplicationFormReview formReview = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        latestSentForm.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_REVIEW_NOT_FOUND
                );
        if (!formReview.getStatus().equals(ReviewStatus.APPROVED)) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        MetadataRegistry nameRegistry = metadataRegistryRepository
                .findByName("name")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );
        MetadataRegistry externalAPIRegistry = metadataRegistryRepository
                .findByName("external_api_id")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );
        MetadataRegistry educationLevelRegistry = metadataRegistryRepository
                .findByName("education_level")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );
        MetadataRegistry associatedSchoolNameRegistry = metadataRegistryRepository
                .findByName("associated_school_name")
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        MetadataValue nameMetadataValue = metadataValueMapper
                .toEntity(
                        latestSentForm.getName(),
                        jobApplicant,
                        nameRegistry
                );
        MetadataValue externalApiIdMetadataValue = metadataValueMapper
                .toEntity(
                        latestSentForm.getExternalApiId(),
                        jobApplicant,
                        externalAPIRegistry
                );

        metadataValueRepository.save(nameMetadataValue);
        metadataValueRepository.save(externalApiIdMetadataValue);

        if (latestSentForm.getEducationLevel() != null) {
            MetadataValue educationLevelMetadataValue = metadataValueMapper
                    .toEntity(
                            latestSentForm.getEducationLevel().toString(),
                            jobApplicant,
                            educationLevelRegistry
                    );
            metadataValueRepository.save(educationLevelMetadataValue);
        }
        if (latestSentForm.getAssociatedSchoolName() != null) {
            MetadataValue associatedSchoolMetadataValue = metadataValueMapper
                    .toEntity(
                            latestSentForm.getAssociatedSchoolName(),
                            jobApplicant,
                            associatedSchoolNameRegistry
                    );
            metadataValueRepository.save(associatedSchoolMetadataValue);
        }

        jobApplicant.setRole(UserRole.RESEARCHER);
    }

    public void updateJobApplicantState(User user) {
        if (!user.getRole().equals(UserRole.JOB_APPLICANT)) {
            throw BusinessExceptions.INCOMPATIBLE_USER_ROLE;
        }

        UserJobApplicationInfo userJobApplicationInfo = userJobApplicationInfoRepository
                .findByUserId(
                        user.getId()
                );

        long lastRejectionTime = userJobApplicationInfo.getLastRejectionTime();
        long timeElapsedSinceRejection = System.currentTimeMillis() - lastRejectionTime;

        switch (userJobApplicationInfo.getJobApplicationStateName()) {
            case CV_REJECTION_COOLDOWN:
                if (timeElapsedSinceRejection >= jobApplicationConfig.getFirstRejectionWaitTimeMs()) {
                    userJobApplicationInfo.setJobApplicationStateName(
                            JobApplicationStateName.READY_SEND_CV_AFTER_FIRST_REJECTION
                    );
                    userJobApplicationInfoRepository.save(userJobApplicationInfo);
                }
                break;
            case LONG_TERM_REJECTION_COOLDOWN:
                if (timeElapsedSinceRejection >= jobApplicationConfig.getSecondRejectionWaitTimeMs()) {
                    userJobApplicationInfo.setJobApplicationStateName(
                            JobApplicationStateName.READY_SEND_FORM
                    );
                    userJobApplicationInfoRepository.save(userJobApplicationInfo);
                }
                break;
        }
    }
}
