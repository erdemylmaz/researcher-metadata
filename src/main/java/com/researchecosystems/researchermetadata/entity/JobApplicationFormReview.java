package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "job_application_form_review")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationFormReview extends BaseEntity {
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_application_form_id", nullable = false)
    private JobApplicationForm jobApplicationForm;

    @Enumerated(EnumType.STRING)
    private ReviewStatus status;
    private String message;

    private long statusChangeEpoch;
}
