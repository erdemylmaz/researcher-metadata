package com.researchecosystems.researchermetadata.entity;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "file_association")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FileAssociation extends BaseEntity {
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "file_info_id", nullable = false)
    private FileInfo fileInfo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FileType type;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
}
