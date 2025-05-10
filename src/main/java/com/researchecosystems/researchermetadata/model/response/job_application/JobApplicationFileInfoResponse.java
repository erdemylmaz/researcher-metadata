package com.researchecosystems.researchermetadata.model.response.job_application;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFileInfoResponse {
    private String fileId;
    private String title;
    private UserResponse owner;
    private FileType type;
    private JobApplicationCVStatus status;
}
