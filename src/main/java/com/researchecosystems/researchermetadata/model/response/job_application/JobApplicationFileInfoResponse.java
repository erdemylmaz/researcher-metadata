package com.researchecosystems.researchermetadata.model.response.job_application;

import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFileInfoResponse {
    private String id;
    private FileResponse fileResponse;
    private ReviewStatus status;
}
