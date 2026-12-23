package com.cloudpilot.system.log;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.service.SysLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 本地操作日志上报：cloud-system 作为日志存储方，直接写入 sys_log
 */
@Component
@RequiredArgsConstructor
public class LocalSysLogReporter implements SysLogReporter {

    private final SysLogService sysLogService;

    @Override
    public void report(SysLogDTO dto) {
        SysLog log = SysLog.of(dto);
        if (log != null) {
            sysLogService.save(log);
        }
    }
}
