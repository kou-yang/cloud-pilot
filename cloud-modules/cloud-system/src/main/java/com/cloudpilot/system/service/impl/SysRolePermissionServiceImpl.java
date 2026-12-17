package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.service.SysRolePermissionService;
import org.springframework.stereotype.Service;

/**
 * 角色权限关联服务实现
 */
@Service
public class SysRolePermissionServiceImpl extends ServiceImpl<SysRolePermissionMapper, SysRolePermission> implements SysRolePermissionService {
}
