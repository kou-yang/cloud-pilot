package com.cloudpilot.common.log.reporter;

import com.cloudpilot.api.system.dto.SysLogDTO;

/**
 * 操作日志上报接口
 *
 * <p>默认实现通过 Feign 上报到 cloud-system 入库；业务服务可自行提供实现（如直接写库）。</p>
 */
public interface SysLogReporter {

    /**
     * 上报一条操作日志
     */
    void report(SysLogDTO dto);
}
