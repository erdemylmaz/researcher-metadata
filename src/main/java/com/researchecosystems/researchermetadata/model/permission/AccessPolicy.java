package com.researchecosystems.researchermetadata.model.permission;

import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class AccessPolicy {
    private final List<Permission> permissions;

    public boolean hasPermission(Permission permission) {
        for (Permission p : permissions) {
            if (p.equals(permission)
                    ||
                    (
                            (p.getAction().equals(permission.getAction()) || p.getAction().equals(PermissionAction.ALL))
                                    && p.getResource().equals(permission.getResource())
                                    && (p.getScope().equals(permission.getScope()) || p.getScope().equals(PermissionScope.ALL))
                    )
            ) {
                return true;
            }
        }

        return false;
    }
}