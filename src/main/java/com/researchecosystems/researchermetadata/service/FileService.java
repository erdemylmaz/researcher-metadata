package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.FileAssociation;
import com.researchecosystems.researchermetadata.entity.FileInfo;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.enums.FileType;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.response.FileResponse;
import com.researchecosystems.researchermetadata.repository.FileAssociationRepository;
import com.researchecosystems.researchermetadata.repository.FileRepository;
import com.researchecosystems.researchermetadata.service.mapper.FileMapper;
import lombok.AllArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FileService {
    private final AuthenticationService authenticationService;
    private final FileMapper cvMapper;
    private final FileRepository fileRepository;
    private final JobApplicationFileService cvService;
    private final FileAssociationRepository fileAssociationRepository;

    public Page<FileResponse> listAll(Pageable pageable) {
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
            Page<FileInfo> filePage = fileRepository.findAll(pageable);
            List<FileResponse> fileResponses = filePage
                    .getContent()
                    .stream()
                    .map(cvMapper::toResponse)
                    .collect(Collectors.toList());
            return new PageImpl<>(fileResponses, pageable, filePage.getTotalElements());
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.CV,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        Page<FileAssociation> associationsPage = fileAssociationRepository.findAllByOwnerId(user.getId(), pageable);
        List<FileResponse> fileResponses = associationsPage
                .getContent()
                .stream()
                .map(association -> cvMapper.toResponse(
                                fileRepository
                                        .findById(
                                                association.getFileInfo().getId()
                                        )
                                        .orElseThrow(() -> BusinessExceptions.FILE_NOT_FOUND_ERROR)
                        )
                )
                .collect(Collectors.toList());
        return new PageImpl<>(fileResponses, pageable, associationsPage.getTotalElements());
    }

    public FileResponse getFile(String fileId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );
        FileInfo file = fileRepository
                .findById(fileId)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );
        FileAssociation fileAssociation = fileAssociationRepository
                .findByFileInfoId(file.getId())
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_ASSOCIATED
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
                || !fileAssociation.getOwner().getId().equals(user.getId())) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        return cvMapper
                .toResponse(file);
    }

    public FileResponse upload(MultipartFile file, FileType fileType) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        switch (fileType) {
            case CV:
                return cvService
                        .upload(file, user);
            default:
                throw BusinessExceptions.UPLOAD_ERROR;
        }
    }

    public Resource download(String fileId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );
        FileInfo file = fileRepository
                .findById(fileId)
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_FOUND_ERROR
                );
        FileAssociation fileAssociation = fileAssociationRepository
                .findByFileInfoId(file.getId())
                .orElseThrow(
                        () -> BusinessExceptions.FILE_NOT_ASSOCIATED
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
                || !fileAssociation.getOwner().getId().equals(user.getId())) {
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
