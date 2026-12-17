package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.mapper.SysPermissionMapper;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.model.dto.DistributePermissionDTO;
import com.cloudpilot.system.service.SysRolePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色权限关联服务实现
 */
@Service
@RequiredArgsConstructor
public class SysRolePermissionServiceImpl extends ServiceImpl<SysRolePermissionMapper, SysRolePermission>
        implements SysRolePermissionService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void distributePermissions(DistributePermissionDTO dto) {
        SysRole role = roleMapper.selectById(dto.getRoleId());
        if (role == null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "角色不存在");
        }
        List<String> permissionIds = dto.getPermissionIds().stream().distinct().toList();
        List<SysPermission> permissions = permissionMapper.selectBatchIds(permissionIds);
        boolean allMatch = permissions.size() == permissionIds.size()
                && permissions.stream().allMatch(permission -> dto.getType().equals(permission.getType()));
        if (!allMatch) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "权限不存在或类型不匹配");
        }
        removeBy(SysRolePermission::getType, dto.getType(), SysRolePermission::getRoleId, dto.getRoleId());
        List<SysRolePermission> list = permissionIds.stream().map(permissionId -> SysRolePermission.builder()
                .type(dto.getType())
                .roleId(dto.getRoleId())
                .permissionId(permissionId)
                .build()).toList();
        this.saveBatch(list);
    }

    @Override
    public List<String> listPermissionIds(String roleId, String type) {
        return listBy(SysRolePermission::getType, type, SysRolePermission::getRoleId, roleId).stream()
                .map(SysRolePermission::getPermissionId)
                .toList();
    }
}
