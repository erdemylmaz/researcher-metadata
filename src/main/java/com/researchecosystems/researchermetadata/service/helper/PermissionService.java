package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.entity.User;
import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class PermissionService {

    public Optional<PermissionScope> getScopeAccess(PermissionAction action, PermissionResource resource, User user) {
        Permission allPermission = Permission.of(
                action,
                resource,
                PermissionScope.ALL
        );

        if (user.getRole().hasPermission(allPermission)) {
            return Optional.of(PermissionScope.ALL);
        }

        Permission selfPermission = Permission.of(
                action,
                resource,
                PermissionScope.SELF
        );

        if (user.getRole().hasPermission(selfPermission)) {
            return Optional.of(PermissionScope.SELF);
        }

        return Optional.empty();
    }
}
