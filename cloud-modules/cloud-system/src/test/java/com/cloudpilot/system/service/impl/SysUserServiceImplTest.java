package com.cloudpilot.system.service.impl;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.service.SysPermissionService;
import com.cloudpilot.system.service.SysRolePermissionService;
import com.cloudpilot.system.service.SysRoleService;
import com.cloudpilot.system.service.SysUserRoleService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysUserServiceImplTest {

    @Test
    void shouldAssembleAuthUserWithRolesAndPermissions() {
        SysUserMapper userMapper = mock(SysUserMapper.class);
        SysUser user = SysUser.builder()
                .id("1")
                .account("admin")
                .password("encoded-password")
                .userName("管理员")
                .type(0)
                .status(true)
                .build();
        when(userMapper.selectOne(any())).thenReturn(user);

        SysUserRoleService userRoleService = mock(SysUserRoleService.class);
        when(userRoleService.listBy(any(), any()))
                .thenReturn(List.of(SysUserRole.builder().userId("1").roleId("r1").build()));
        SysRoleService roleService = mock(SysRoleService.class);
        when(roleService.listByIds(any()))
                .thenReturn(List.of(SysRole.builder().id("r1").code("admin").build()));
        SysRolePermissionService rolePermissionService = mock(SysRolePermissionService.class);
        when(rolePermissionService.listIn(any(), any()))
                .thenReturn(List.of(SysRolePermission.builder().roleId("r1").permissionId("p1").build()));
        SysPermissionService permissionService = mock(SysPermissionService.class);
        when(permissionService.listIn(any(), any()))
                .thenReturn(List.of(SysPermission.builder().id("p1").code("user:save").status(true).build()));

        SysUserServiceImpl service = new SysUserServiceImpl(
                userRoleService, roleService, rolePermissionService, permissionService, mock(PasswordEncoder.class));
        ReflectionTestUtils.setField(service, "baseMapper", userMapper);

        UserAuthDTO result = service.getAuthUserByAccount("admin");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getAccount()).isEqualTo("admin");
        assertThat(result.getPassword()).isEqualTo("encoded-password");
        assertThat(result.getRoles()).containsExactly("admin");
        assertThat(result.getPermissions()).containsExactly("user:save");
    }
}
