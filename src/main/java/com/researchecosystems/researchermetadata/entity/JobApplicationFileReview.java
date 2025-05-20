package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.job_application.ReviewStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "job_application_file_review")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationFileReview extends BaseEntity {
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_application_file_info_id", nullable = false)
    private JobApplicationFileInfo jobApplicationFileInfo;

    @Enumerated(EnumType.STRING)
    private ReviewStatus status;
    private String message;

    private long statusChangeEpoch;
}
