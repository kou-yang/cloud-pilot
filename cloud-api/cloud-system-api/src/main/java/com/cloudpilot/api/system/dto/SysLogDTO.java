package com.cloudpilot.api.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "操作日志传输对象")
public class SysLogDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "链路追踪id")
    private String traceId;

    @Schema(description = "日志级别")
    private String level;

    @Schema(description = "日志时间")
    private LocalDateTime time;

    @Schema(description = "日志内容")
    private String content;

    @Schema(description = "操作用户id")
    private String userId;

    @Schema(description = "所属服务名称")
    private String service;

    @Schema(description = "模块名称")
    private String module;

    @Schema(description = "操作描述")
    private String operation;

    @Schema(description = "处理方法（类名#方法名）")
    private String method;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "请求地址")
    private String requestUri;

    @Schema(description = "请求参数（JSON，已脱敏）")
    private String requestParams;

    @Schema(description = "耗时（毫秒）")
    private Long costTime;

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "客户端IP")
    private String ip;
}
