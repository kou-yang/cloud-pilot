package com.cloudpilot.system.service;

import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.model.dto.DistributeRoleDTO;

import java.util.List;

/**
 * 用户角色关联服务
 */
public interface SysUserRoleService extends BaseService<SysUserRole> {

    /**
     * 给用户分配角色，先删除旧关联再批量保存
     */
    void distributeRoles(DistributeRoleDTO dto);

    /**
     * 查询用户拥有的角色id集合
     */
    List<String> listRoleIdsByUserId(String userId);
}
