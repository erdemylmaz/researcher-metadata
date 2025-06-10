package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.config.JobApplicationConfig;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.CooldownExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.UserJobApplicationInfoRepository;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
public class LongTermRejectionCooldownState extends JobApplicationState {
    private final User user;
    private final UserJobApplicationInfo userJobApplicationInfo;
    private final JobApplicationStateFactory jobApplicationStateFactory;
    private final JobApplicationConfig jobApplicationConfig;
    private final UserJobApplicationInfoRepository userJobApplicationInfoRepository;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        long lastRejectionTime = userJobApplicationInfo.getLastRejectionTime();
        long timeElapsedSinceRejection = System.currentTimeMillis() - lastRejectionTime;

        if (timeElapsedSinceRejection < jobApplicationConfig.getSecondRejectionWaitTimeMs()) {
            long remainingTime = jobApplicationConfig.getSecondRejectionWaitTimeMs() - timeElapsedSinceRejection;
            throw CooldownExceptions.FORM_COOLDOWN_EXCEPTION.apply(remainingTime);
        }

        userJobApplicationInfo.setJobApplicationStateName(
                JobApplicationStateName.READY_SEND_FORM
        );
        userJobApplicationInfoRepository.save(userJobApplicationInfo);
        JobApplicationState newState = jobApplicationStateFactory
                .createState(
                        user
                );

        return newState.handleSendForm(request);
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        long remainingTime = jobApplicationConfig.getSecondRejectionWaitTimeMs() -
                (
                        System.currentTimeMillis() -
                        userJobApplicationInfo.getLastRejectionTime()
                );

        throw CooldownExceptions.CV_COOLDOWN_EXCEPTION.apply(remainingTime);
    }
}
