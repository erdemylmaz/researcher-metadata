package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.AddMetadataRegistryRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataRegistryResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.service.mapper.MetadataRegistryMapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MetadataRegistryService {
    private final AuthenticationService authenticationService;
    private final MetadataRegistryMapper metadataRegistryMapper;
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final MetadataValueService metadataValueService;

    public Page<MetadataRegistryResponse> getAll(Pageable pageable) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.METADATA_REGISTRY,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        Page<MetadataRegistry> metadataRegistryPage = metadataRegistryRepository.findAll(pageable);
        List<MetadataRegistryResponse> metadataRegistryResponses = metadataRegistryPage
                .getContent()
                .stream()
                .map(metadataRegistryMapper::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(metadataRegistryResponses, pageable, metadataRegistryPage.getTotalElements());
    }

    public MetadataRegistryResponse add(AddMetadataRegistryRequest request) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.METADATA_REGISTRY,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        Optional<MetadataRegistry> alreadyExist = metadataRegistryRepository
                .findByName(request.getName());

        if (alreadyExist.isPresent()) {
            throw BusinessExceptions.METADATA_REGISTRY_ALREADY_EXIST_ERROR;
        }

        MetadataRegistry metadataRegistry = metadataRegistryMapper
                .toEntity(request);
        MetadataRegistry savedRegistry = metadataRegistryRepository.save(metadataRegistry);

        return metadataRegistryMapper
                .toResponse(savedRegistry);
    }

    public MetadataRegistryResponse update(String registryId, String newName) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.UPDATE,
                PermissionResource.METADATA_REGISTRY,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findById(registryId)
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );
        metadataRegistry.setName(newName);
        MetadataRegistry savedRegistry = metadataRegistryRepository.save(metadataRegistry);

        return metadataRegistryMapper
                .toResponse(savedRegistry);
    }

    public MetadataRegistryResponse delete(String registryId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.DELETE,
                PermissionResource.METADATA_REGISTRY,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        MetadataRegistry metadataRegistry = metadataRegistryRepository
                .findById(registryId)
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        metadataValueService.deleteEntriesByMetadataRegistry(metadataRegistry);
        metadataRegistryRepository.delete(metadataRegistry);

        return metadataRegistryMapper
                .toResponse(metadataRegistry);
    }
}
