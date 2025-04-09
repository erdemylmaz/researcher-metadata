package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.CVFile;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CVMapper {
    @Value("${file.upload.root-path}")
    private String root;
    private final UUIDService uuidService;
    private final UserMapper userMapper;

    public CVFile toEntity(MultipartFile file, User owner) {
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isEmpty()) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        String fileExtension = originalFilename.substring(
                originalFilename.lastIndexOf('.') + 1
        );
        String fileName = String.format(
                "%s.%s",
                uuidService.generateUUID("CV"),
                fileExtension
        );
        CVFile cvFile = new CVFile();
        cvFile.setName(fileName);
        cvFile.setPath(
                getFilePath(
                        cvFile.getName()
                )
        );
        cvFile.setTitle(originalFilename);
        cvFile.setSize(file.getSize());
        cvFile.setOwner(owner);

        return cvFile;
    }

    public FileResponse toResponse(CVFile cvFile) {
        return new FileResponse(
                cvFile.getId(),
                cvFile.getTitle(),
                cvFile.getSize(),
                userMapper
                        .toResponse(cvFile.getOwner())
        );
    }

    private String getFilePath(String fileName) {
        return String.format(
                "%s/%d/%d/%d/%s",
                root,
                LocalDateTime.now().getYear(),
                LocalDateTime.now().getMonth().ordinal(),
                LocalDateTime.now().getDayOfMonth(),
                fileName
        );
    }
}
