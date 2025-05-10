package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "file_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FileInfo extends BaseEntity {
    private String name;
    private String title;
    private String path;
    private long size;
}
