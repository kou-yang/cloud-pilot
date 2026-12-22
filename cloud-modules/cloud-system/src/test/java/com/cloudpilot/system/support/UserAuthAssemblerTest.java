package com.cloudpilot.system.support;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.system.entity.*;
import com.cloudpilot.system.mapper.SysPermissionMapper;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserAuthAssemblerTest {

    @Test
    void shouldAssembleRolesAndEnabledPermissions() {
        SysUserRoleMapper userRoleMapper = mock(SysUserRoleMapper.class);
        when(userRoleMapper.selectList(any())).thenReturn(List.of(
                SysUserRole.builder().userId("1").roleId("r1").build(),
                SysUserRole.builder().userId("1").roleId("r1").build()));
        SysRoleMapper roleMapper = mock(SysRoleMapper.class);
        when(roleMapper.selectBatchIds(any())).thenReturn(List.of(SysRole.builder().id("r1").code("admin").build()));
        SysRolePermissionMapper rolePermissionMapper = mock(SysRolePermissionMapper.class);
        when(rolePermissionMapper.selectList(any())).thenReturn(List.of(
                SysRolePermission.builder().roleId("r1").permissionId("p1").build(),
                SysRolePermission.builder().roleId("r1").permissionId("p2").build()));
        SysPermissionMapper permissionMapper = mock(SysPermissionMapper.class);
        when(permissionMapper.selectList(any())).thenReturn(List.of(
                SysPermission.builder().id("p1").code("user:save").status(true).build()));

        UserAuthAssembler assembler = new UserAuthAssembler(
                userRoleMapper, roleMapper, rolePermissionMapper, permissionMapper);
        SysUser user = SysUser.builder()
                .id("1")
                .account("admin")
                .password("encoded")
                .userName("管理员")
                .phone("13800138000")
                .type(0)
                .status(true)
                .build();

        UserAuthDTO result = assembler.assemble(user);

        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getPhone()).isEqualTo("13800138000");
        assertThat(result.getRoles()).containsExactly("admin");
        assertThat(result.getPermissions()).containsExactly("user:save");
    }
}
