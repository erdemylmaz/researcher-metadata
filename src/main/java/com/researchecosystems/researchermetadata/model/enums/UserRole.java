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
                            PermissionScope.INDIVIDUAL
                    ),
                    Permission.of(
                            PermissionAction.CREATE,
                            PermissionResource.CV,
                            PermissionScope.INDIVIDUAL
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.CV,
                            PermissionScope.INDIVIDUAL
                    )
            ))
    ),
    HR_SPECIALIST(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.INDIVIDUAL
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.JOB_APPLICANT
                    ),
                    Permission.of(
                            PermissionAction.ALL,
                            PermissionResource.CV,
                            PermissionScope.ALL
                    )
            ))
    ),
    RESEARCHER(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.INDIVIDUAL
                    )
            ))
    ),
    EDITOR(
            new AccessPolicy(List.of(
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.INDIVIDUAL
                    ),
                    Permission.of(
                            PermissionAction.READ,
                            PermissionResource.USER,
                            PermissionScope.RESEARCHER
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
                            PermissionScope.ADMIN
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
