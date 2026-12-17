package com.cloudpilot.system.service;

import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.model.dto.DistributePermissionDTO;

import java.util.List;

/**
 * 角色权限关联服务
 */
public interface SysRolePermissionService extends BaseService<SysRolePermission> {

    /**
     * 给角色分配指定类型的权限，先删除旧关联再批量保存
     */
    void distributePermissions(DistributePermissionDTO dto);

    /**
     * 查询角色在指定资源类型下拥有的权限id集合
     */
    List<String> listPermissionIds(String roleId, String type);
}
