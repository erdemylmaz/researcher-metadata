package com.researchecosystems.researchermetadata.model.response.job_application;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFileInfoResponse {
    private String id;
    private String fileId;
    private String title;
    private long size;
    private UserResponse owner;
    private FileType type;
    private ReviewStatus status;
}
