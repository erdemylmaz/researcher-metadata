package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.model.enums.EducationLevel;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationForm {
    private String name;
    private String associatedSchoolName;
    private String externalAPIID;
    private EducationLevel educationLevel;
}
