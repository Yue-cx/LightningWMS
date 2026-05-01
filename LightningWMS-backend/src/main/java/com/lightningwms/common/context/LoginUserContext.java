package com.lightningwms.common.context;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class LoginUserContext {

    private final Long userId;
    private final String username;
    private final String realName;
    private final String avatar;
    private final List<String> roles;
    private final List<String> permissions;

    public LoginUserContext(Long userId, String username, String realName, String avatar, List<String> roles, List<String> permissions) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.avatar = avatar;
        this.roles = roles == null ? Collections.emptyList() : List.copyOf(roles);
        this.permissions = permissions == null ? Collections.emptyList() : List.copyOf(permissions);
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRealName() {
        return realName;
    }

    public String getAvatar() {
        return avatar;
    }

    public List<String> getRoles() {
        return roles;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public boolean hasAnyRole(Set<String> allowedRoles) {
        if (allowedRoles == null || allowedRoles.isEmpty() || roles.isEmpty()) {
            return false;
        }
        return roles.stream().anyMatch(allowedRoles::contains);
    }

    public boolean hasAnyPermission(Set<String> allowedPermissions) {
        if (allowedPermissions == null || allowedPermissions.isEmpty() || permissions.isEmpty()) {
            return false;
        }
        return permissions.stream().anyMatch(allowedPermissions::contains);
    }
}
