package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.job_application.state.*;
import com.researchecosystems.researchermetadata.repository.*;
import com.researchecosystems.researchermetadata.service.helper.CVMapper;
import com.researchecosystems.researchermetadata.service.helper.JobApplicationFormMapper;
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
    private final JobApplicationCVLogRepository jobApplicationCVLogRepository;
    private final JobApplicationFormLogRepository jobApplicationFormLogRepository;

    public JobApplicationState createState(User user) {
        switch (user.getJobApplicationStateName()) {
            case READY_SEND_FORM:
                return new ReadySendFormState(
                        user,
                        jobApplicationFormMapper,
                        jobApplicationFormRepository,
                        userRepository,
                        jobApplicationFormLogRepository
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
                        jobApplicationCVLogRepository
                );
            case WAIT_CV_ACCEPTANCE:
                return new WaitCVAcceptanceState(
                        user
                );
            default:
                throw new IllegalArgumentException("UNKNOWN JOB APPLICATION STATE");
        }
    }
}
