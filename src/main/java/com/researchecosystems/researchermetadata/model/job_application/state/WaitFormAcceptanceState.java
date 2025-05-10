package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import org.springframework.web.multipart.MultipartFile;

public class WaitFormAcceptanceState extends JobApplicationState {
    public WaitFormAcceptanceState(User user) {
        super(user);
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
    }

    public FileResponse handleSendCV(MultipartFile fileInfo) {
        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
    }
}
