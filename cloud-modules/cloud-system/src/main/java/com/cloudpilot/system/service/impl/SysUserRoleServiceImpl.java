package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import com.cloudpilot.system.model.dto.DistributeRoleDTO;
import com.cloudpilot.system.service.SysUserRoleService;
import com.cloudpilot.system.session.LoginUserSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Function;

/**
 * 用户角色关联服务实现
 */
@Service
@RequiredArgsConstructor
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {

    private final SysRoleMapper roleMapper;
    private final LoginUserSessionService sessionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void distributeRoles(DistributeRoleDTO dto) {
        List<String> roleIds = CollStreamUtils.toDistinctList(dto.getRoleIds(), Function.identity());
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        if (roles.size() != roleIds.size()) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "角色不存在");
        }
        removeBy(SysUserRole::getUserId, dto.getUserId());
        List<SysUserRole> list = CollStreamUtils.toList(roleIds, roleId -> {
            return SysUserRole.builder()
                    .userId(dto.getUserId())
                    .roleId(roleId)
                    .build();
        });
        this.saveBatch(list);
        sessionService.refreshByUserIds(List.of(dto.getUserId()));
    }

    @Override
    public List<String> listRoleIdsByUserId(String userId) {
        return CollStreamUtils.toList(listBy(SysUserRole::getUserId, userId), SysUserRole::getRoleId);
    }
}
