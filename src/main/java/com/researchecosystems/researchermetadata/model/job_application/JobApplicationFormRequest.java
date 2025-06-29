package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFormRequest {
    @NotBlank(message = "Name can't be empty!")
    @NotNull(message = "Name is required!")
    private String name;

    private String associatedSchoolName;

    @NotBlank(message = "External API ID can't be empty!")
    @NotNull(message = "External API ID is required!")
    private String externalApiId;
    private EducationLevel educationLevel;
}
