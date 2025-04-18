package com.researchecosystems.researchermetadata.service;

import com.researchecosystems.researchermetadata.entity.Metadata;
import com.researchecosystems.researchermetadata.entity.MetadataRegistry;
import com.researchecosystems.researchermetadata.entity.MetadataValue;
import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.exception.BusinessExceptions;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import com.researchecosystems.researchermetadata.repository.MetadataRegistryRepository;
import com.researchecosystems.researchermetadata.repository.MetadataValueRepository;
import com.researchecosystems.researchermetadata.repository.UserRepository;
import com.researchecosystems.researchermetadata.service.helper.MetadataMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class MetadataService {

    private final AuthenticationService authenticationService;
    private final MetadataValueRepository metadataValueRepository;
    private final MetadataMapper metadataMapper;
    private final MetadataRegistryRepository metadataRegistryRepository;
    private final UserRepository userRepository;

    public Metadata getResearcherMetadata(String researcherId) {
        System.out.println("ResearcherId: " + researcherId);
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

            List<MetadataValue> values = metadataValueRepository
                    .findAllByOwnerId(researcherId);

            return metadataMapper
                    .toEntity(values);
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

        List<MetadataValue> values = metadataValueRepository
                .findAllByOwnerId(user.getId());

        return metadataMapper
                .toEntity(values);
    }

    public Metadata getResearcherMetadataFilteredByRegistryId(String registryId) {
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

        List<MetadataValue> values = metadataValueRepository
                .findAllByRegistryId(registry.getId());

        return metadataMapper
                .toEntity(values);
    }
}
