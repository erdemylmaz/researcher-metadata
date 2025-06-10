package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.entity.UserJobApplicationInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
public class WaitFormAcceptanceState extends JobApplicationState {
    private final User user;
    private final UserJobApplicationInfo userJobApplicationInfo;

    public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form) {
        throw BusinessExceptions.INVALID_STATE_FOR_FORM_SEND_ALREADY_HAS_UNREVIEWED;
    }

    public JobApplicationFileInfoResponse handleSendCV(MultipartFile fileInfo) {
        throw BusinessExceptions.INVALID_STATE_FOR_CV_SEND_INCOMPLETE_FORM_STAGE;
    }
}
