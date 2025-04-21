package com.researchecosystems.researchermetadata.model.permission;

import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class AccessPolicy {
    private final List<Permission> permissions;

    public boolean hasPermission(Permission requested) {
        for (Permission p : permissions) {
            if (p.covers(requested)) {
                return true;
            }
        }

        return false;
    }
}