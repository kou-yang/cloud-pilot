package com.cloudpilot.system.service;

import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.model.dto.RolePageDTO;
import com.cloudpilot.system.model.dto.RoleSaveDTO;
import com.cloudpilot.system.model.dto.RoleUpdateDTO;
import com.cloudpilot.system.model.vo.RoleDetailVO;
import com.cloudpilot.system.model.vo.RolePageVO;

/**
 * 角色服务
 */
public interface SysRoleService extends BaseService<SysRole> {

    /**
     * 根据角色编码查询角色
     */
    default SysRole getByCode(String code) {
        return lambdaQuery().eq(SysRole::getCode, code).one();
    }

    /**
     * 新增角色，校验角色编码唯一
     */
    SysRole save(RoleSaveDTO dto);

    /**
     * 删除角色，同时清理角色权限和用户角色关联
     */
    void remove(String id);

    /**
     * 更新角色信息
     */
    SysRole update(RoleUpdateDTO dto);

    /**
     * 分页查询角色
     */
    CommonPage<RolePageVO> page(RolePageDTO dto);

    /**
     * 查询角色详情
     */
    RoleDetailVO getDetail(String id);
}
