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
}
