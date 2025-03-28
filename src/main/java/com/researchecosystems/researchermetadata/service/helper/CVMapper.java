package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.CVFile;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@AllArgsConstructor
public class CVMapper {
    private final UUIDService uuidService;
    private final UserMapper userMapper;

    public CVFile toEntity(MultipartFile file, User owner) {
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isEmpty()) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        CVFile cvFile = new CVFile();
        cvFile.setName(
                uuidService.generateUUID(
                        "CV"
                )
                        + "."
                        + originalFilename.substring(
                        originalFilename.lastIndexOf('.') + 1
                )
        );
        cvFile.setTitle(originalFilename);
        cvFile.setOwner(owner);

        return cvFile;
    }

    public FileResponse toResponse(CVFile cvFile) {
        return new FileResponse(
                cvFile.getId(),
                cvFile.getTitle(),
                userMapper
                        .toResponse(cvFile.getOwner())
        );
    }
}
