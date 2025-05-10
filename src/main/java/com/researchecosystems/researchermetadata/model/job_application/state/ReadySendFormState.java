package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.JobApplicationForm;
import com.researchecosystems.researchermetadata.entity.JobApplicationFormLog;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationFormStatus;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormLogRepository;
import com.researchecosystems.researchermetadata.repository.JobApplicationFormRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.JobApplicationFormMapper;
import org.springframework.web.multipart.MultipartFile;

public class ReadySendFormState extends JobApplicationState {
    private final JobApplicationFormMapper jobApplicationFormMapper;
    private final JobApplicationFormRepository jobApplicationFormRepository;
    private final UserRepository userRepository;
    private final JobApplicationFormLogRepository jobApplicationFormLogRepository;

    public ReadySendFormState(User user,
                              JobApplicationFormMapper jobApplicationFormMapper,
                              JobApplicationFormRepository jobApplicationFormRepository,
                              UserRepository userRepository,
                              JobApplicationFormLogRepository jobApplicationFormLogRepository) {
        super(user);
        this.jobApplicationFormMapper = jobApplicationFormMapper;
        this.jobApplicationFormRepository = jobApplicationFormRepository;
        this.userRepository = userRepository;
        this.jobApplicationFormLogRepository = jobApplicationFormLogRepository;
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        JobApplicationForm form = jobApplicationFormMapper
                .toEntity(request, getUser());
        jobApplicationFormRepository.save(form);

        getUser().setJobApplicationStateName(
                JobApplicationStateName.WAIT_FORM_ACCEPTANCE
        );
        userRepository.save(getUser());

        JobApplicationFormLog log = new JobApplicationFormLog();
        log.setJobApplicationForm(form);
        log.setStatus(JobApplicationFormStatus.WAITING_FOR_ACCEPTANCE);
        jobApplicationFormLogRepository.save(log);

        return jobApplicationFormMapper
                .toResponse(form);
    }

    public FileResponse handleSendCV(MultipartFile file) {
        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
    }
}
