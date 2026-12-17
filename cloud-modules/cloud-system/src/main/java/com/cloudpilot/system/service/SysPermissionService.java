package com.cloudpilot.system.service;

import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.model.dto.PermissionPageDTO;
import com.cloudpilot.system.model.dto.PermissionSaveDTO;
import com.cloudpilot.system.model.dto.PermissionUpdateDTO;
import com.cloudpilot.system.model.vo.PermissionDetailVO;
import com.cloudpilot.system.model.vo.PermissionPageVO;

import java.util.List;

/**
 * 权限服务
 */
public interface SysPermissionService extends BaseService<SysPermission> {

    /**
     * 新增权限，校验同类型下权限标识唯一
     */
    SysPermission save(PermissionSaveDTO dto);

    /**
     * 删除权限，同时清理角色权限关联
     */
    void remove(String id);

    /**
     * 更新权限信息
     */
    SysPermission update(PermissionUpdateDTO dto);

    /**
     * 分页查询权限
     */
    CommonPage<PermissionPageVO> page(PermissionPageDTO dto);

    /**
     * 查询权限详情
     */
    PermissionDetailVO getDetail(String id);

    /**
     * 按资源类型和状态查询全部权限
     */
    List<SysPermission> all(String type, Boolean status);
}
