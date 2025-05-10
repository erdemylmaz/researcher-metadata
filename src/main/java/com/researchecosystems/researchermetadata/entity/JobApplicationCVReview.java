package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationCVStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "job_application_cv_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationCVReview extends BaseEntity {
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "file_id", nullable = false)
    private FileInfo file;

    private JobApplicationCVStatus status;
    private String message;

    private long statusChangeEpoch;
}
