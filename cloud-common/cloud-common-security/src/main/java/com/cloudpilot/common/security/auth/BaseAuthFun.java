package com.cloudpilot.common.security.auth;

import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

/**
 * 权限校验 SpEL 方法集合
 */
public class BaseAuthFun {

    public Boolean hasRole(String role) {
        return currentRoles().contains(role);
    }

    public Boolean hasRoles(String... roles) {
        return currentRoles().containsAll(Arrays.asList(roles));
    }

    public Boolean hasAnyRole(String... roles) {
        return Arrays.stream(roles).anyMatch(currentRoles()::contains);
    }

    public Boolean hasPermission(String permission) {
        return currentPermissions().contains(permission);
    }

    public Boolean hasPermissions(String... permissions) {
        return currentPermissions().containsAll(Arrays.asList(permissions));
    }

    public Boolean hasAnyPermission(String... permissions) {
        return Arrays.stream(permissions).anyMatch(currentPermissions()::contains);
    }

    private Set<String> currentPermissions() {
        LoginUser user = UserHolder.get();
        if (user == null || user.getPermissions() == null) {
            return Collections.emptySet();
        }
        return user.getPermissions();
    }

    private Set<String> currentRoles() {
        LoginUser user = UserHolder.get();
        if (user == null || user.getRoles() == null) {
            return Collections.emptySet();
        }
        return user.getRoles();
    }
}
