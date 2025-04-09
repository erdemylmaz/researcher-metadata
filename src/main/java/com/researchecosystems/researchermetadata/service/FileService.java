package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.CVFileRepository;
import com.researchecosystems.researchermetadata.service.helper.CVMapper;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FileService {
    private final AuthenticationService authenticationService;
    private final CVMapper cvMapper;
    private final CVFileRepository cvFileRepository;

    public List<FileResponse> listAll() {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission allPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        if (user.getRole().hasPermission(allPermission)) {
            return cvFileRepository
                    .findAll()
                    .stream()
                    .map(cvMapper::toResponse)
                    .collect(Collectors.toList());
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return cvFileRepository
                .findAllByOwnerId(user.getId())
                .stream()
                .map(cvMapper::toResponse)
                .collect(Collectors.toList());
    }

    public FileResponse getFile(String fileId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );
        FileInfo file = cvFileRepository
                .findById(fileId)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );

        Permission allPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        if (user.getRole().hasPermission(allPermission)) {
            return cvMapper
                    .toResponse(file);
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)
                || !file.getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return cvMapper
                .toResponse(file);
    }

    public FileResponse upload(MultipartFile file) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );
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

        cvFileRepository.save(fileInfo);

        return cvMapper
                .toResponse(fileInfo);
    }

    public Resource download(String fileId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );
        FileInfo file = cvFileRepository
                .findById(fileId)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );

        Permission allPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.ALL
        );

        if (user.getRole().hasPermission(allPermission)) {
            return getResource(file);
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)
                || !file.getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return getResource(file);
    }

    private Resource getResource(FileInfo file) {
        Path rootPath = Paths.get("").toAbsolutePath();
        Path filePath = rootPath.resolve(file.getPath()).normalize();
        Resource resource;

        try {
            resource = new UrlResource(filePath.toUri());
        } catch (MalformedURLException e) {
            throw BusinessExceptions.DOWNLOAD_ERROR;
        }

        if (!resource.exists()
                || !resource.isReadable()) {
            throw BusinessExceptions.DOWNLOAD_ERROR;
        }

        return resource;
    }
}
