package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import com.cloudpilot.system.model.dto.DistributeRoleDTO;
import com.cloudpilot.system.service.SysUserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户角色关联服务实现
 */
@Service
@RequiredArgsConstructor
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {

    private final SysRoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void distributeRoles(DistributeRoleDTO dto) {
        List<String> roleIds = dto.getRoleIds().stream().distinct().toList();
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "角色不存在");
        }
        removeBy(SysUserRole::getUserId, dto.getUserId());
        List<SysUserRole> list = roleIds.stream().map(roleId -> SysUserRole.builder()
                .userId(dto.getUserId())
                .roleId(roleId)
                .build()).toList();
        this.saveBatch(list);
    }

    @Override
    public List<String> listRoleIdsByUserId(String userId) {
        return listBy(SysUserRole::getUserId, userId).stream()
                .map(SysUserRole::getRoleId)
                .toList();
    }
}
