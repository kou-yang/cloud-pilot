package com.cloudpilot.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志分页返回
 */
@Data
@Schema(description = "日志分页数据")
public class LogPageVO {

    @Schema(description = "日志id")
    private String id;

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

    @Schema(description = "服务名称")
    private String service;

    @Schema(description = "模块名称")
    private String module;

    @Schema(description = "操作描述")
    private String operation;

    @Schema(description = "处理方法")
    private String method;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "请求地址")
    private String requestUri;

    @Schema(description = "请求参数")
    private String requestParams;

    @Schema(description = "耗时(毫秒)")
    private Long costTime;

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "客户端IP")
    private String ip;
}
