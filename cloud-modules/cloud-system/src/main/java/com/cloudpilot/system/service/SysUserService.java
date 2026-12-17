package com.cloudpilot.system.service;

import com.cloudpilot.common.data.service.BaseService;
import com.cloudpilot.system.entity.SysUser;

/**
 * 用户服务
 */
public interface SysUserService extends BaseService<SysUser> {

    default SysUser getByAccount(String account) {
        return lambdaQuery().eq(SysUser::getAccount, account).one();
    }
}
