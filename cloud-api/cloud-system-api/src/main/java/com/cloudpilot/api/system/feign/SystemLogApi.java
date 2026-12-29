package com.cloudpilot.api.system.feign;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.common.base.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 系统服务操作日志接口（服务间内部调用）
 */
@FeignClient(name = "cloud-system", contextId = "systemLogApi", path = "/system/log")
public interface SystemLogApi {

    /**
     * 上报操作日志
     *
     * @param dto 操作日志
     * @return 结果
     */
    @PostMapping("/report")
    Result<Void> report(@RequestBody SysLogDTO dto);
}
