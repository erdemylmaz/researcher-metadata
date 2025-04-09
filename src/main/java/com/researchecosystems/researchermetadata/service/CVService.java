package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.service.helper.CVMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
@AllArgsConstructor
public class CVService {
    private final CVMapper cvMapper;
    private final FileRepository fileRepository;

    public FileResponse upload(MultipartFile file, User user) {
        FileInfo fileInfo = cvMapper
                .toEntity(file, user);

        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        try {
            Path destination = Paths.get(fileInfo.getPath());
            Files.createDirectories(destination.getParent());

            Files.copy(
                    file.getInputStream(),
                    destination
            );
        } catch (IOException e) {
            throw BusinessExceptions.UPLOAD_ERROR;
        }

        fileRepository.save(fileInfo);

        return cvMapper
                .toResponse(fileInfo);
    }
}
