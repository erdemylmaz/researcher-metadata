package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.entity.User;
import lombok.Getter;

@Getter
public abstract class JobApplicationState {
    private final User user;

    public JobApplicationState(User user) {
        this.user = user;
    }

    abstract public void handleSendForm(JobApplicationForm form);

    abstract public void handleSendCV(JobApplicationFileInfo fileInfo);

    public String getName() {
        return this.getClass().getSimpleName();
    }
}
