package com.cloudpilot.system.datascope;

import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CustomDataScopeProviderTest {

    private final CustomDataScopeProvider provider = new CustomDataScopeProvider();

    @AfterEach
    void tearDown() {
        UserHolder.remove();
    }

    @Test
    void shouldFallbackToSelfWhenNoLoginUserOrPermission() {
        assertThat(provider.getPermissions()).containsExactly("self");

        UserHolder.set(LoginUser.builder().userId("1").permissions(Set.of("user:save")).build());
        assertThat(provider.getPermissions()).containsExactly("self");
    }

    @Test
    void shouldExtractDataScopePermissionsFromRedisSession() {
        UserHolder.set(LoginUser.builder()
                .userId("1")
                .permissions(Set.of("user:save", "all", "depart"))
                .build());

        assertThat(provider.getPermissions()).containsExactlyInAnyOrder("all", "depart");
    }
}
