package com.cloudpilot.system.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.system.entity.*;
import com.cloudpilot.system.mapper.SysPermissionMapper;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * 用户认证信息组装：从数据库查询用户的角色编码与权限标识
 */
@Component
@RequiredArgsConstructor
public class UserAuthAssembler {

    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;

    public UserAuthDTO assemble(SysUser user) {
        List<String> roleIds = CollStreamUtils.toDistinctList(
                userRoleMapper.selectList(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, user.getId())),
                SysUserRole::getRoleId);
        Set<String> roleCodes = roleIds.isEmpty() ? Set.of()
                : CollStreamUtils.toSet(roleMapper.selectBatchIds(roleIds), SysRole::getCode);
        Set<String> permissionCodes = Set.of();
        if (!roleIds.isEmpty()) {
            List<String> permissionIds = CollStreamUtils.toDistinctList(
                    rolePermissionMapper.selectList(Wrappers.<SysRolePermission>lambdaQuery()
                            .in(SysRolePermission::getRoleId, roleIds)),
                    SysRolePermission::getPermissionId);
            if (!permissionIds.isEmpty()) {
                permissionCodes = CollStreamUtils.toSet(
                        permissionMapper.selectList(Wrappers.<SysPermission>lambdaQuery()
                                .in(SysPermission::getId, permissionIds)
                                .eq(SysPermission::getStatus, true)),
                        SysPermission::getCode);
            }
        }
        return UserAuthDTO.builder()
                .id(user.getId())
                .account(user.getAccount())
                .password(user.getPassword())
                .userName(user.getUserName())
                .phone(user.getPhone())
                .gender(user.getGender())
                .avatar(user.getAvatar())
                .type(user.getType())
                .status(user.getStatus())
                .roles(roleCodes)
                .permissions(permissionCodes)
                .build();
    }
}
