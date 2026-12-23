package com.cloudpilot.common.log.reporter;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.api.system.feign.SystemLogApi;
import lombok.RequiredArgsConstructor;

/**
 * 远程操作日志上报：通过 Feign 上报到 cloud-system 入库
 */
@RequiredArgsConstructor
public class RemoteSysLogReporter implements SysLogReporter {

    private final SystemLogApi systemLogApi;

    @Override
    public void report(SysLogDTO dto) {
        systemLogApi.report(dto);
    }
}
