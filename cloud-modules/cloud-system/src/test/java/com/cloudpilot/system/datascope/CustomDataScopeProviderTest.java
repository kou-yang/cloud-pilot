package com.cloudpilot.system.datascope;

import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.service.SysUserService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomDataScopeProviderTest {

    private final SysUserService userService = mock(SysUserService.class);
    private final CustomDataScopeProvider provider = new CustomDataScopeProvider(userService);

    @Test
    void shouldFallbackToSelfWhenNoDataScopePermission() {
        when(userService.listUserPermissions(any(), eq("dataScope"))).thenReturn(List.of());

        assertThat(provider.getPermissions()).containsExactly("self");
    }

    @Test
    void shouldReturnDistinctPermissionCodes() {
        when(userService.listUserPermissions(any(), eq("dataScope"))).thenReturn(List.of(
                SysPermission.builder().id("1").code("all").type("dataScope").status(true).build(),
                SysPermission.builder().id("2").code("all").type("dataScope").status(true).build(),
                SysPermission.builder().id("3").code("self").type("dataScope").status(true).build()
        ));

        assertThat(provider.getPermissions()).containsExactlyInAnyOrder("all", "self");
    }
}
