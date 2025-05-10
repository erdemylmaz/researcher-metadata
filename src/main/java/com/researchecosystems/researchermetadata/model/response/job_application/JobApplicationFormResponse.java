package com.researchecosystems.researchermetadata.model.response.job_application;


import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationFormStatus;
import com.researchecosystems.researchermetadata.model.response.UserResponse;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFormResponse {
    private String formID;
    private UserResponse owner;
    private String associatedSchoolName;
    private String externalAPIID;
    private EducationLevel educationLevel;
    private JobApplicationFormStatus state;
}
