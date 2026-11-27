package com.example.lumiBackendApi.security;

import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Small helper used by controllers to read the signed-in user and enforce roles.
 * The filter already guarantees the attribute exists for /api/** requests,
 * but require*() is defensive in case a route is ever excluded from the filter.
 */
public final class Authorization {

    public static final String AUTH_USER_ATTRIBUTE = "authUser";

    private Authorization() {
    }

    public static AuthUser require(HttpServletRequest request) {
        Object value = request.getAttribute(AUTH_USER_ATTRIBUTE);
        if (value instanceof AuthUser authUser) {
            return authUser;
        }
        throw new UnauthorizedException("Authentication required");
    }

    public static AuthUser requireAdmin(HttpServletRequest request) {
        AuthUser user = require(request);
        if (user.role() != UserRole.ADMIN) {
            throw new ForbiddenException("Admin role required");
        }
        return user;
    }

    public static AuthUser requireStaff(HttpServletRequest request) {
        AuthUser user = require(request);
        if (user.role() != UserRole.ADMIN && user.role() != UserRole.MODERATOR) {
            throw new ForbiddenException("Moderator or admin role required");
        }
        return user;
    }
}
