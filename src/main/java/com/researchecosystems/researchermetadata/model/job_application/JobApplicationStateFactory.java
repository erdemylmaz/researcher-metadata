package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.job_application.state.*;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.mapper.CVMapper;
import com.researchecosystems.researchermetadata.service.mapper.JobApplicationFormMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JobApplicationStateFactory {
    private final JobApplicationFormMapper jobApplicationFormMapper;
    private final CVMapper cvMapper;

    private final FileRepository fileRepository;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final UserRepository userRepository;
    private final FileAssociationRepository fileAssociationRepository;
    private final JobApplicationCVReviewRepository jobApplicationCVReviewRepository;
    private final JobApplicationFormReviewRepository jobApplicationFormReviewRepository;

    public JobApplicationState createState(User user) {
        switch (user.getJobApplicationStateName()) {
            case READY_SEND_FORM:
                return new ReadySendFormState(
                        user,
                        jobApplicationFormMapper,
                        jobApplicationFormRepository,
                        userRepository,
                        jobApplicationFormReviewRepository
                );
            case WAIT_FORM_ACCEPTANCE:
                return new WaitFormAcceptanceState(
                        user
                );
            case READY_SEND_CV:
                return new ReadySendCVState(
                        user,
                        cvMapper,
                        fileRepository,
                        userRepository,
                        fileAssociationRepository,
                        jobApplicationCVReviewRepository
                );
            case WAIT_CV_ACCEPTANCE:
                return new WaitCVAcceptanceState(
                        user
                );
            case CV_REJECTION_COOLDOWN:
                return new CVRejectionCooldownState(
                        user
                );
            case READY_SEND_CV_AFTER_FIRST_REJECTION:
                return new ReadySendCVAfterFirstRejectionState(
                        user,
                        cvMapper,
                        fileRepository,
                        userRepository,
                        fileAssociationRepository,
                        jobApplicationCVReviewRepository
                );
            case WAIT_CV_ACCEPTANCE_AFTER_FIRST_REJECTION:
                return new WaitCVAcceptanceAfterFirstRejectionState(user);
            case LONG_TERM_REJECTION_COOLDOWN:
                return new LongTermRejectionCooldownState(
                        user
                );
            case COMPLETED:
                return new CompletedState(user);
            default:
                throw new IllegalArgumentException("UNKNOWN JOB APPLICATION STATE");
        }
    }
}
