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
public class CompletedState extends JobApplicationState {
    private final User user;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest request) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_FORM_SEND;
        exception.setMessage(
                "You can't send form because you are already completed job application process."
        );

        throw exception;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile file) {
        BusinessException exception = BusinessExceptions.INVALID_STATE_FOR_CV_SEND;
        exception.setMessage(
                "You can't send cv because you are already completed job application process."
        );

        throw exception;
    }
}
