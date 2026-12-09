package com.fhtechnikum.toogodtogo_clone.security;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

public final class ResourcePermissions {

    private ResourcePermissions() {
    }

    // not in course material: users can access their own resources and admins can access all
    public static void requireOwnerOrAdmin(UserPrincipal principal, UUID ownerId) {
        if (!principal.getId().equals(ownerId) && !"ROLE_ADMIN".equals(principal.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}
