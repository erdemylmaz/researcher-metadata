package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.MetadataRegistryType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;

@Entity
@Table(name = "metadata_registry")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MetadataRegistry extends BaseEntity {
    private String name;

    @Enumerated(EnumType.STRING)
    private MetadataRegistryType type;
}
