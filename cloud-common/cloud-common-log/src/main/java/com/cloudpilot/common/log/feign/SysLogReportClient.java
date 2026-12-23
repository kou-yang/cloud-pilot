package com.cloudpilot.common.log.feign;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.log.dto.SysLogDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 日志上报 Feign 客户端（服务间内部调用）
 */
@FeignClient(name = "cloud-system", contextId = "sysLogReportClient", path = "/admin/log")
public interface SysLogReportClient {

    /**
     * 上报操作日志
     */
    @PostMapping("/report")
    Result<Void> report(@RequestBody SysLogDTO dto);
}
