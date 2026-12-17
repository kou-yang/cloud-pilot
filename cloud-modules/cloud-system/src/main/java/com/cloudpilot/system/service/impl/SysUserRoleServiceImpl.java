package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import com.cloudpilot.system.service.SysUserRoleService;
import org.springframework.stereotype.Service;

/**
 * 用户角色关联服务实现
 */
@Service
public class SysUserRoleServiceImpl extends ServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {
}
