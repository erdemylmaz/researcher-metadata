package com.researchecosystems.researchermetadata.model.response;

import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import lombok.*;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class JobApplicantUserResponse {
    private UserResponse userResponse;
    private JobApplicationStateName stateName;
}
