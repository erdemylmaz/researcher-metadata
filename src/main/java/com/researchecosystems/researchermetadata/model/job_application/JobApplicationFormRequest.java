package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFormRequest {
    private String name;
    private String associatedSchoolName;
    private String externalAPIID;
    private EducationLevel educationLevel;
}
