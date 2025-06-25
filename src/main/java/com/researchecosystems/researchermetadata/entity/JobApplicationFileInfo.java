package com.researchecosystems.researchermetadata.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

@Entity
@Table(name = "job_application_file_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationFileInfo extends BaseEntity {
    @JoinColumn(name = "file_id", nullable = false)
    @OneToOne
    private FileInfo fileInfo;

    @JoinColumn(name = "file_association_id", nullable = false)
    @OneToOne
    private FileAssociation fileAssociation;
}
