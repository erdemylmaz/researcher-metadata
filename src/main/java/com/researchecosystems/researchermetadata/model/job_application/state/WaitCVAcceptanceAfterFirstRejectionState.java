package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import org.springframework.web.multipart.MultipartFile;

public class WaitCVAcceptanceAfterFirstRejectionState extends JobApplicationState {
    public WaitCVAcceptanceAfterFirstRejectionState(User user) {
        super(user);
    }

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
    }

    public FileResponse handleSendCV(MultipartFile file) {
        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
    }
}
