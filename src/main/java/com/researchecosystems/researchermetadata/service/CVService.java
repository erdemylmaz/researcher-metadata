package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.job_application.JobApplicationStateFactory;
import com.researchecosystems.researchermetadata.model.job_application.state.JobApplicationState;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@AllArgsConstructor
public class CVService {
    private final JobApplicationStateFactory jobApplicationStateFactory;

    public FileResponse upload(MultipartFile file, User user) {
        JobApplicationState userState = jobApplicationStateFactory.createState(user);

        return userState.handleSendCV(file);
    }
}
