package com.cloudpilot.system.service;

import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysRole;

/**
 * 角色服务
 */
public interface SysRoleService extends BaseService<SysRole> {

    default SysRole getByCode(String code) {
        return lambdaQuery().eq(SysRole::getCode, code).one();
    }
}
