package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.*;
import com.researchecosystems.researchermetadata.exception.BusinessException;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@AllArgsConstructor
public class LongTermRejectionCooldownState extends JobApplicationState {
    private final User user;
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final JobApplicationConfig jobApplicationConfig;
    private final UserRepository userRepository;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        long lastRejectionTime = Math.max(
                getLatestRejectedJobApplicationFormRejectionTime(),
                getLatestRejectedJobApplicationFileRejectionTime()
        );
        long timeElapsedSinceRejection = System.currentTimeMillis() - lastRejectionTime;

        if (timeElapsedSinceRejection < jobApplicationConfig.getSecondRejectionWaitTimeMs()) {
            long remainingTime = jobApplicationConfig.getFirstRejectionWaitTimeMs() - timeElapsedSinceRejection;
            BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
            exception.setMessage(
                    "You can't send form now. You have left " + remainingTime + "ms cooldown."
            );
            throw exception;
        }

        user.setJobApplicationStateName(
                JobApplicationStateName.READY_SEND_FORM
        );
        JobApplicationState newState = jobApplicationStateFactory
                .createState(
                        userRepository.save(user)
                );

        return newState.handleSendForm(request);
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        long lastRejectionTime = Math.max(
                getLatestRejectedJobApplicationFormRejectionTime(),
                getLatestRejectedJobApplicationFileRejectionTime()
        );
        long timeElapsedSinceRejection = System.currentTimeMillis() - lastRejectionTime;

        long remainingTime = jobApplicationConfig.getFirstRejectionWaitTimeMs() - timeElapsedSinceRejection;
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        exception.setMessage(
                "You can't send cv now. You have left " + remainingTime + "ms cooldown to send FORM."
        );

        throw exception;
    }

    private long getLatestRejectedJobApplicationFormRejectionTime() {
        List<JobApplicationForm> userForms = jobApplicationFormRepository
                .findAllByOwnerIdOrderByCreatedDateDesc(
                        user.getId()
                );
        if (userForms.isEmpty()) {
            throw BusinessExceptions.JOB_APPLICATION_FORM_NOT_FOUND;
        }

        JobApplicationForm latestSentForm = userForms.get(0);
        JobApplicationFormReview review = jobApplicationFormReviewRepository
                .findByJobApplicationFormId(
                        latestSentForm.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.JOB_APPLICATION_FORM_REVIEW_NOT_FOUND
                );

        if (!review.getStatus().equals(
                ReviewStatus.REJECTED
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        return review.getStatusChangeEpoch();
    }

    private long getLatestRejectedJobApplicationFileRejectionTime() {
        List<JobApplicationFileInfo> userJobApplicationFiles = jobApplicationFileInfoRepository
                .findAllByFileAssociation_OwnerIdOrderByFileInfoCreatedDateDesc(
                        user.getId()
                );
        if (userJobApplicationFiles.isEmpty()) {
            throw BusinessExceptions.FILE_NOT_FOUND_ERROR;
        }

        JobApplicationFileInfo latestSentFile = userJobApplicationFiles.get(0);
        JobApplicationFileReview review = jobApplicationFileReviewRepository
                .findByJobApplicationFileInfoId(
                        latestSentFile.getFileInfo().getId()
                );

        if (!review.getStatus().equals(
                ReviewStatus.REJECTED
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        return review.getStatusChangeEpoch();
    }
}
