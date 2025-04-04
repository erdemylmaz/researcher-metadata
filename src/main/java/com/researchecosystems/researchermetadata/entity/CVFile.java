package com.researchecosystems.researchermetadata.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "cv_file")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CVFile extends BaseEntity {
    private String name;
    private String title;
    private String path;
    private long size;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}
