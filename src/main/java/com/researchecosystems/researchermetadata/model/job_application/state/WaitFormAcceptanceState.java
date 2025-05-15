package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessException;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
public class WaitFormAcceptanceState extends JobApplicationState {
    private final User user;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
        exception.setMessage(
                "You can't send FORM now. You already have unreviewed FORM."
        );

        throw exception;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile fileInfo) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        exception.setMessage(
                "You can't send CV now. You have to complete FORM part first."
        );

        throw exception;
    }
}
