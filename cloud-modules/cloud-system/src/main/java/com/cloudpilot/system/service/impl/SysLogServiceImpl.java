package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.mapper.SysLogMapper;
import com.cloudpilot.system.service.SysLogService;
import org.springframework.stereotype.Service;

/**
 * 日志服务实现
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {
}
