package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileInfo;
import com.researchecosystems.researchermetadata.entity.JobApplicationFileReview;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessException;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileInfoRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFileReviewRepository;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@AllArgsConstructor
public class CVRejectionCooldownState extends JobApplicationState {
    private final User user;
    private final UserJobApplicationInfo userJobApplicationInfo;
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final JobApplicationConfig jobApplicationConfig;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;
    private final JobApplicationFileInfoRepository jobApplicationFileInfoRepository;
    private final JobApplicationFileReviewRepository jobApplicationFileReviewRepository;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND_COMPLETED_FORM_STAGE;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        long lastRejectionTime = getLatestRejectedJobApplicationFileRejectionTime();
        long timeElapsedSinceRejection = System.currentTimeMillis() - lastRejectionTime;

        if (timeElapsedSinceRejection < jobApplicationConfig.getFirstRejectionWaitTimeMs()) {
            long remainingTime = jobApplicationConfig.getFirstRejectionWaitTimeMs() - timeElapsedSinceRejection;
            BusinessException exception = BusinessExceptions.CV_COOLDOWN_EXCEPTION;
            exception.setCooldownDuration(remainingTime);

            throw exception;
        }

        userJobApplicationInfo.setJobApplicationStateName(
                JobApplicationStateName.READY_SEND_CV_AFTER_FIRST_REJECTION
        );
        userJobApplicationInfoRepository.save(userJobApplicationInfo);
        JobApplicationState newState = jobApplicationStateFactory
                .createState(
                        user
                );

        return newState.handleSendCV(file);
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
                        latestSentFile.getId()
                );

        if (!review.getStatus().equals(
                ReviewStatus.REJECTED
        )) {
            throw BusinessExceptions.UNEXPECTED_USER_STATE;
        }

        return review.getStatusChangeEpoch();
    }
}
