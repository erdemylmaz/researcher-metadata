package com.researchecosystems.researchermetadata.model.permission;

import com.researchecosystems.researchermetadata.model.enums.UserRole;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Permission {
    private final PermissionAction action;
    private final PermissionResource resource;
    private final PermissionScope scope;
    private final UserRole targetRole;

    public static Permission of(PermissionAction action, PermissionResource resource, PermissionScope scope) {
        return new Permission(action, resource, scope, null);
    }

    public static Permission of(PermissionAction action, PermissionResource resource, UserRole role) {
        return new Permission(action, resource, PermissionScope.SELF, role);
    }

    public boolean covers(Permission requested) {
        if (this.resource != requested.resource) {
            return false;
        }

        if (this.action != PermissionAction.ALL && this.action != requested.getAction()) {
            return false;
        }

        if (this.scope != PermissionScope.ALL && this.scope != requested.getScope()) {
            return false;
        }

        if (targetRole != null && requested.targetRole != null && this.targetRole != requested.targetRole) {
            return false;
        }

        return true;
    }
}
