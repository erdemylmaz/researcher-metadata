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

    public static Permission of(PermissionAction action, PermissionResource resource, PermissionScope scope) {
        return new Permission(action, resource, scope);
    }

    public static Permission of(PermissionAction action, PermissionResource resource, UserRole role) {
        switch (role) {
            case ADMIN:
                return of(action, resource, PermissionScope.ADMIN);
            case HR_SPECIALIST:
                return of(action, resource, PermissionScope.HR_SPECIALIST);
            case EDITOR:
                return of(action, resource, PermissionScope.EDITOR);
            case RESEARCHER:
                return of(action, resource, PermissionScope.RESEARCHER);
            case JOB_APPLICANT:
                return of(action, resource, PermissionScope.JOB_APPLICANT);
        }

        return of(action, resource, PermissionScope.INDIVIDUAL);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof Permission)) return false;
        Permission other = (Permission) obj;
        return action.equals(other.action)
                && resource.equals(other.resource)
                && scope.equals(other.scope);
    }
}
