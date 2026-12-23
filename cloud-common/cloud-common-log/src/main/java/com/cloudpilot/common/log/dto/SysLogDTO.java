package com.cloudpilot.common.log.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志传输对象（服务间上报使用）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLogDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String traceId;

    private String level;

    private LocalDateTime time;

    private String content;

    private String userId;

    /**
     * 所属服务名称
     */
    private String service;

    /**
     * 模块名称
     */
    private String module;

    /**
     * 操作描述
     */
    private String operation;

    /**
     * 处理方法（类名#方法名）
     */
    private String method;

    /**
     * 请求方式
     */
    private String requestMethod;

    /**
     * 请求地址
     */
    private String requestUri;

    /**
     * 请求参数（JSON，已脱敏）
     */
    private String requestParams;

    /**
     * 耗时（毫秒）
     */
    private Long costTime;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 客户端 IP
     */
    private String ip;
}
