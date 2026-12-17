package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.mapper.SysPermissionMapper;
import com.cloudpilot.system.service.SysPermissionService;
import org.springframework.stereotype.Service;

/**
 * 权限服务实现
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {
}
