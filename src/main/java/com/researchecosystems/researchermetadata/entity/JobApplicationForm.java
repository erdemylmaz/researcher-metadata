package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.job_application.EducationLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "job_application_form")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationForm extends BaseEntity {
    private String name;
    private String externalApiId;
    private String associatedSchoolName;

    @Enumerated(EnumType.STRING)
    private EducationLevel educationLevel;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}
