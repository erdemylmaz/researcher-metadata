package com.researchecosystems.researchermetadata.model.job_application;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobApplicationFileInfo {
    private FileInfo file;
    private FileAssociation association;
}
