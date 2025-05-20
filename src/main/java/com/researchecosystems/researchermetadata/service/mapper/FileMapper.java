package com.researchecosystems.researchermetadata.service.mapper;

import com.researchecosystems.researchermetadata.config.FileConfig;
import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.model.response.job_application.JobApplicationFileInfoResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.service.helper.UUIDService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FileMapper {
    private final FileConfig fileConfig;
    private final UUIDService uuidService;
    private final UserMapper userMapper;
    private final FileAssociationRepository fileAssociationRepository;

    public FileInfo toEntity(MultipartFile file) {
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
        fileInfo.setTitle(originalFilename);
        fileInfo.setSize(file.getSize());

        return fileInfo;
    }

    public FileResponse toResponse(FileInfo fileInfo) {
        FileAssociation fileAssociation = fileAssociationRepository
                .findByFileInfoId(
                        fileInfo.getId()
                )
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_ASSOCIATED
                );

        return new FileResponse(
                fileInfo.getId(),
                fileInfo.getTitle(),
                fileInfo.getSize(),
                userMapper
                        .toResponse(
                                fileAssociation.getOwner()
                        ),
                fileAssociation.getType()
        );
    }

    public FileResponse toResponse(JobApplicationFileInfoResponse jobApplicationFileInfoResponse) {
        return new FileResponse(
                jobApplicationFileInfoResponse.getFileId(),
                jobApplicationFileInfoResponse.getTitle(),
                jobApplicationFileInfoResponse.getSize(),
                jobApplicationFileInfoResponse.getOwner(),
                jobApplicationFileInfoResponse.getType()
        );
    }

    public String getFilePath(String fileName) {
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
