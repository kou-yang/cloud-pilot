package com.cloudpilot.common.security.auth;

import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class BaseAuthFunTest {

    private final BaseAuthFun authFun = new BaseAuthFun();

    @AfterEach
    void clear() {
        UserHolder.remove();
    }

    @Test
    void shouldCheckPermission() {
        UserHolder.set(LoginUser.builder()
                .userId("1")
                .permissions(Set.of("user:save", "user:page"))
                .roles(Set.of("admin"))
                .build());

        assertThat(authFun.hasPermission("user:save")).isTrue();
        assertThat(authFun.hasPermissions("user:save", "user:page")).isTrue();
        assertThat(authFun.hasAnyPermission("user:delete", "user:page")).isTrue();
        assertThat(authFun.hasPermission("user:delete")).isFalse();
    }

    @Test
    void shouldCheckRole() {
        UserHolder.set(LoginUser.builder()
                .userId("1")
                .roles(Set.of("admin", "operator"))
                .build());

        assertThat(authFun.hasRole("admin")).isTrue();
        assertThat(authFun.hasRoles("admin", "operator")).isTrue();
        assertThat(authFun.hasAnyRole("guest", "operator")).isTrue();
        assertThat(authFun.hasRole("guest")).isFalse();
    }

    @Test
    void shouldReturnFalseWhenNoLoginUser() {
        assertThat(authFun.hasPermission("user:save")).isFalse();
        assertThat(authFun.hasRole("admin")).isFalse();
    }
}
