package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.model.request.AddMetadataValueRequest;
import com.researchecosystems.researchermetadata.model.response.MetadataValueResponse;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.mapper.MetadataValueMapper;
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
public class MetadataValueService {
    private final MetadataValueRepository metadataValueRepository;
    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final MetadataValueMapper metadataValueMapper;

    public MetadataValueResponse add(AddMetadataValueRequest request) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.CREATE,
                PermissionResource.METADATA_VALUE,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        User owner = userRepository
                .findById(request.getOwnerId())
                .orElseThrow(
                        () -> BusinessExceptions.USER_NOT_FOUND
                );
        MetadataRegistry registry = metadataRegistryRepository
                .findById(request.getRegistryId())
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        Optional<MetadataValue> alreadyExist = metadataValueRepository
                .findByOwnerIdAndRegistryId(owner.getId(), registry.getId());

        if (alreadyExist.isPresent()) {
            throw BusinessExceptions.METADATA_VALUE_ALREADY_EXIST_ERROR;
        }

        MetadataValue metadataValue = metadataValueMapper
                .toEntity(request, owner, registry);
        MetadataValue savedMetadataValue = metadataValueRepository.save(metadataValue);

        return metadataValueMapper
                .toResponse(savedMetadataValue);
    }

    public MetadataValueResponse update(String valueId, String value) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.UPDATE,
                PermissionResource.METADATA_VALUE,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        MetadataValue metadataValue = metadataValueRepository
                .findById(valueId)
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );

        if (!metadataValue.getRegistry().getType().isValidValue(value)) {
            throw BusinessExceptions.INVALID_METADATA_VALUE_FOR_REGISTRY_ERROR;
        }

        metadataValue.setValue(value);
        MetadataValue updatedMetadataValue = metadataValueRepository.save(metadataValue);

        return metadataValueMapper
                .toResponse(updatedMetadataValue);
    }

    public MetadataValueResponse delete(String valueId) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.DELETE,
                PermissionResource.METADATA_VALUE,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        MetadataValue metadataValue = metadataValueRepository
                .findById(valueId)
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_VALUE_NOT_FOUND_ERROR
                );
        metadataValueRepository.delete(metadataValue);

        return metadataValueMapper
                .toResponse(metadataValue);
    }

    public void deleteEntriesByMetadataRegistry(MetadataRegistry registry) {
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

        metadataValueRepository.deleteAll(
                metadataValueRepository
                        .findAllByRegistryId(registry.getId())
        );
    }

    public Page<MetadataValueResponse> getResearcherMetadata(String researcherId, Pageable pageable) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission allPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.METADATA,
                PermissionScope.ALL
        );

        if (user.getRole().hasPermission(allPermission)) {
            if (!userRepository.findById(researcherId).isPresent()) {
                throw BusinessExceptions.USER_NOT_FOUND;
            }
            Page<MetadataValue> metadataValuePage = metadataValueRepository.findAllByOwnerId(researcherId, pageable);
            List<MetadataValueResponse> metadataValueResponses = metadataValuePage
                    .getContent()
                    .stream()
                    .map(metadataValueMapper::toResponse)
                    .collect(Collectors.toList());

            return new PageImpl<>(metadataValueResponses, pageable, metadataValuePage.getTotalElements());
        }

        Permission selfPermission = Permission.of(
                PermissionAction.READ,
                PermissionResource.METADATA,
                PermissionScope.SELF
        );

        if (!user.getRole().hasPermission(selfPermission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        if (!user.getId().equals(researcherId)) {
            if (userRepository.findById(researcherId).isPresent()) {
                throw BusinessExceptions.UNAUTHORIZED;
            }

            throw BusinessExceptions.USER_NOT_FOUND;
        }

        Page<MetadataValue> metadataValuePage = metadataValueRepository.findAllByOwnerId(user.getId(), pageable);
        List<MetadataValueResponse> metadataValueResponses = metadataValuePage
                .getContent()
                .stream()
                .map(metadataValueMapper::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(metadataValueResponses, pageable, metadataValuePage.getTotalElements());
    }

    public Page<MetadataValueResponse> getResearcherMetadataFilteredByRegistryId(String registryId, Pageable pageable) {
        User user = authenticationService
                .getAuthenticatedUser()
                .orElseThrow(
                        () -> BusinessExceptions.ACCOUNT_MISSING
                );

        Permission permission = Permission.of(
                PermissionAction.READ,
                PermissionResource.METADATA,
                PermissionScope.ALL
        );

        if (!user.getRole().hasPermission(permission)) {
            throw BusinessExceptions.UNAUTHORIZED;
        }

        MetadataRegistry registry = metadataRegistryRepository
                .findById(registryId)
                .orElseThrow(
                        () -> BusinessExceptions.METADATA_REGISTRY_NOT_FOUND_ERROR
                );

        Page<MetadataValue> metadataValuePage = metadataValueRepository.findAllByRegistryId(registry.getId(), pageable);
        List<MetadataValueResponse> metadataValueResponses = metadataValuePage
                .getContent()
                .stream()
                .map(metadataValueMapper::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(metadataValueResponses, pageable, metadataValuePage.getTotalElements());
    }
}
