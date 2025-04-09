package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.config.FileConfig;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CVMapper {
    private final FileConfig fileConfig;
    private final UUIDService uuidService;
    private final UserMapper userMapper;

    public FileInfo toEntity(MultipartFile file, User owner) {
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || originalFilename.isEmpty()) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        String fileExtension = originalFilename.substring(
                originalFilename.lastIndexOf('.') + 1
        );
        String fileName = String.format(
                "%s.%s",
                uuidService.generateUUID(),
                fileExtension
        );
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(fileName);
        fileInfo.setPath(
                getFilePath(
                        fileInfo.getName()
                )
        );
        fileInfo.setType(FileType.CV);
        fileInfo.setTitle(originalFilename);
        fileInfo.setSize(file.getSize());
        fileInfo.setOwner(owner);

        return fileInfo;
    }

    public FileResponse toResponse(FileInfo fileInfo) {
        return new FileResponse(
                fileInfo.getId(),
                fileInfo.getTitle(),
                fileInfo.getSize(),
                userMapper
                        .toResponse(fileInfo.getOwner())
        );
    }

    private String getFilePath(String fileName) {
        return String.format(
                "%s/%d/%d/%d/%s",
                fileConfig.getRoot(),
                LocalDateTime.now().getYear(),
                LocalDateTime.now().getMonth().ordinal(),
                LocalDateTime.now().getDayOfMonth(),
                fileName
        );
    }
}
