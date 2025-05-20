package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.mapper.UserMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final MetadataValueService metadataValueService;
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;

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
        if(!formReview.getStatus().equals(ReviewStatus.APPROVED)) {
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

        metadataValueService.add(
                new AddMetadataValueRequest(
                        jobApplicant.getId(),
                        nameRegistry.getId(),
                        latestSentForm.getName()
                )
        );
        metadataValueService.add(
                new AddMetadataValueRequest(
                        jobApplicant.getId(),
                        externalAPIRegistry.getId(),
                        latestSentForm.getExternalAPIID()
                )
        );
        if (latestSentForm.getEducationLevel() != null) {
            metadataValueService.add(
                    new AddMetadataValueRequest(
                            jobApplicant.getId(),
                            educationLevelRegistry.getId(),
                            latestSentForm.getEducationLevel().toString()
                    )
            );
        }
        if (latestSentForm.getAssociatedSchoolName() != null) {
            metadataValueService.add(
                    new AddMetadataValueRequest(
                            jobApplicant.getId(),
                            associatedSchoolNameRegistry.getId(),
                            latestSentForm.getAssociatedSchoolName()
                    )
            );
        }

        jobApplicant.setRole(UserRole.RESEARCHER);
    }
}
