package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@NoArgsConstructor
public abstract class JobApplicationState {
    abstract public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form);

    abstract public JobApplicationFileInfoResponse handleSendCV(MultipartFile file);

    public String getName() {
        return this.getClass().getSimpleName();
    }
}
