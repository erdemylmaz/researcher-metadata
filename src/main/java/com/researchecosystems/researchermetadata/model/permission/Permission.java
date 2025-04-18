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
        if (this.action.equals(PermissionAction.ALL) || this.action.equals(requested.getAction())) {
            if (this.resource.equals(requested.getResource())) {
                if (requested.getTargetRole() != null) {
                    return this.scope.equals(PermissionScope.ALL)
                            || (targetRole != null && targetRole.equals(requested.getTargetRole()));
                }

                return this.scope.equals(PermissionScope.ALL) || scope.equals(requested.getScope());
            }
        }

        return false;
    }

    @Override
    public String toString() {
        return String.format("Permission[%s, %s, %s, %s]", action, resource, scope, targetRole);
    }
}
