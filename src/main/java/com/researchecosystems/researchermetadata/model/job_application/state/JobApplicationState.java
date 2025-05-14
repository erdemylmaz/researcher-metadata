package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import org.springframework.web.multipart.MultipartFile;

public abstract class JobApplicationState {
    public JobApplicationState() {
        throw new RuntimeException("Cannot create a JobApplicationState without a user.");
    }

    abstract public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form);

    abstract public JobApplicationFileInfoResponse handleSendCV(MultipartFile file);

    public String getName() {
        return this.getClass().getSimpleName();
    }
}
