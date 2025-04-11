package com.researchecosystems.researchermetadata.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "metadata_value")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetadataValue extends BaseEntity {
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "registry_id", nullable = false)
    private MetadataRegistry registry;

    private String value;
}