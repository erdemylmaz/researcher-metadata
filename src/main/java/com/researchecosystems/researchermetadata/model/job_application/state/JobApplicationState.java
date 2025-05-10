package com.researchecosystems.researchermetadata.model.job_application.state;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationFormRequest;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFormResponse;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

@Getter
public abstract class JobApplicationState {
    private final User user;

    public JobApplicationState(User user) {
        this.user = user;
    }

    abstract public JobApplicationFormResponse handleSendForm(JobApplicationFormRequest form);

    abstract public FileResponse handleSendCV(MultipartFile file);

    public String getName() {
        return this.getClass().getSimpleName();
    }
}
