package com.cloudpilot.common.log.reporter;

import com.cloudpilot.common.log.dto.SysLogDTO;
import com.cloudpilot.common.log.feign.SysLogReportClient;
import lombok.RequiredArgsConstructor;

/**
 * 远程操作日志上报：通过 Feign 上报到 cloud-system 入库
 */
@RequiredArgsConstructor
public class RemoteSysLogReporter implements SysLogReporter {

    private final SysLogReportClient reportClient;

    @Override
    public void report(SysLogDTO dto) {
        reportClient.report(dto);
    }
}
