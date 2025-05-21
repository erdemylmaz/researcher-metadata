package com.researchecosystems.researchermetadata.model.enums;

import com.researchecosystems.researchermetadata.model.permission.AccessPolicy;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import lombok.Getter;

import java.util.List;

@Getter
public enum UserRole {
    JOB_APPLICANT(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.CREATE,
                            PermissionResource.CV,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.CV,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.CREATE,
                            PermissionResource.FORM,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.FORM,
                            PermissionScope.SELF
                    )
            ))
    ),
    HR_SPECIALIST(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            UserRole.JOB_APPLICANT
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.CV,
                            PermissionScope.ALL
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.FORM,
                            PermissionScope.ALL
                    ),
                    Permission.of(
                            PermissionAction.CREATE,
                            PermissionResource.METADATA_VALUE,
                            PermissionScope.ALL
                    )
            ))
    ),
    RESEARCHER(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.METADATA,
                            PermissionScope.SELF
                    )
            ))
    ),
    EDITOR(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.SELF
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            UserRole.RESEARCHER
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.METADATA_REGISTRY,
                            PermissionScope.ALL
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.METADATA_VALUE,
                            PermissionScope.ALL
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.METADATA,
                            PermissionScope.ALL
                    )
            ))
    ),
    ADMIN(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.ALL
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.CV,
                            PermissionScope.ALL
                    )
            ))
    );

    private final AccessPolicy accessPolicy;

    UserRole(AccessPolicy accessPolicy) {
        this.accessPolicy = accessPolicy;
    }

    public boolean hasPermission(Permission permission) {
        return accessPolicy.hasPermission(permission);
    }
}
