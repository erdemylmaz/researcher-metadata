package com.researchecosystems.researchermetadata.model.request;

import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ReviewCVRequest {
    private JobApplicationCVStatus status;
    private String message;
}
