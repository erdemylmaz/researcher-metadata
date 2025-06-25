package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.job_application.JobApplicationStateName;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.Nullable;

import javax.persistence.*;

@Entity
@Table(name = "user_job_application_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserJobApplicationInfo extends BaseEntity {
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    private JobApplicationStateName jobApplicationStateName;

    @Column(nullable = true)
    private long lastRejectionTime;

    @Column(nullable = true)
    private String rejectionReason;

    @Column(nullable = true)
    private String lastRejectionType;
}
