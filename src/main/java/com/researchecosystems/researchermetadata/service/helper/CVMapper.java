package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.CVFile;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@AllArgsConstructor
public class CVMapper {
    private final UUIDService uuidService;

    public CVFile toEntity(MultipartFile file, User owner) {
        CVFile cvFile = new CVFile();
        cvFile.setName(
                uuidService.generateUUID(
                        "CV_FILE"
                )
        );
        cvFile.setTitle(file.getOriginalFilename());
        cvFile.setOwner(owner);

        return cvFile;
    }

    public FileResponse toResponse(CVFile cvFile) {
        return new FileResponse(
                cvFile.getId(),
                cvFile.getTitle()
        );
    }
}
