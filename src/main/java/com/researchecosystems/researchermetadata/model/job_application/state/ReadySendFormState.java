package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessException;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFormMapper;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
public class ReadySendFormState extends JobApplicationState {
    private final User user;
    private final JobApplicationFormMapper jobApplicationFormMapper;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final UserRepository userRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.FORM,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        JobApplicationForm form = jobApplicationFormMapper
                .toEntity(request, user);
        form = jobApplicationFormRepository.save(form);

        user.setJobApplicationStateName(
                JobApplicationStateName.WAIT_FORM_ACCEPTANCE
        );
        userRepository.save(user);

        JobApplicationFormReview review = new JobApplicationFormReview();
        review.setJobApplicationForm(form);
        review.setStatus(ReviewStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationFormReviewRepository.save(review);

        return jobApplicationFormMapper
                .toResponse(form);
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        exception.setMessage(
                "You have to complete FORM part to send CV."
        );

        throw exception;
    }
}
