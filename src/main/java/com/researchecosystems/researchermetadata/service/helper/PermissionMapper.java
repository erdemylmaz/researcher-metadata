package com.researchecosystems.researchermetadata.service.helper;

import com.researchecosystems.researchermetadata.model.permission.Permission;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionAction;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionResource;
import com.researchecosystems.researchermetadata.model.permission.enums.PermissionScope;
import org.springframework.stereotype.Service;

@Service
public class PermissionMapper {
    public Permission getPermission(String name) {
        name = name.toUpperCase();
        String[] parts = name.split(":");

        if (parts.length < 3) {
            throw new IllegalArgumentException("Invalid permission name format: " + name);
        }

        try {
            PermissionAction action = PermissionAction.valueOf(parts[0]);
            PermissionScope scope = PermissionScope.valueOf(parts[1]);
            PermissionResource resource = PermissionResource.valueOf(parts[2]);

            return Permission.of(action, resource, scope);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid permission name values: " + name, e);
        }
    }
}