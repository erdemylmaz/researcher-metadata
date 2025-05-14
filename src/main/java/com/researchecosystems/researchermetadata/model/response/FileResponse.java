package com.researchecosystems.researchermetadata.model.response;

import com.researchecosystems.researchermetadata.model.enums.FileType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileResponse {
    private String fileId;
    private String title;
    private long size;
    private UserResponse owner;
    private FileType type;
}
