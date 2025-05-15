package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JobApplicationFormMapper {
    private final UserMapper userMapper;
    private final JobApplicationFormReviewRepository jobApplicationFormLogRepository;

    public JobApplicationForm toEntity(JobApplicationFormRequest request, User owner) {
        JobApplicationForm form = new JobApplicationForm();
        if (request == null
                || request.getName() == null
                || request.getExternalAPIID() == null) {
            throw BusinessExceptions.INVALID_JOB_APPLICATION_FORM_DATA;
        }
        EducationLevel educationLevel = form.getEducationLevel() != null
                ? form.getEducationLevel()
                : EducationLevel.NOT_DECLARED;
        String associatedSchoolName = form.getAssociatedSchoolName() != null
                ? form.getAssociatedSchoolName()
                : "No School Given.";

        form.setOwner(owner);
        form.setName(request.getName());
        form.setExternalAPIID(request.getExternalAPIID());
        form.setEducationLevel(educationLevel);
        form.setAssociatedSchoolName(associatedSchoolName);

        return form;
    }

    public JobApplicationFormResponse toResponse(JobApplicationForm form) {
        JobApplicationFormReview review = jobApplicationFormLogRepository
                .findByJobApplicationFormId(
                        form.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_REVIEW_NOT_FOUND
                );

        return new JobApplicationFormResponse(
                form.getId(),
                userMapper.toResponse(
                        form.getOwner()
                ),
                form.getAssociatedSchoolName(),
                form.getExternalAPIID(),
                form.getEducationLevel(),
                review.getStatus()
        );
    }
}
