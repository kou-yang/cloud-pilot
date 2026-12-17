package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.service.SysRoleService;
import org.springframework.stereotype.Service;

/**
 * 角色服务实现
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {
}
