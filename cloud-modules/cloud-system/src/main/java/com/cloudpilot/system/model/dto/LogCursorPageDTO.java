package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 日志游标分页查询参数
 */
@Data
@Schema(description = "日志游标分页查询参数")
public class LogCursorPageDTO {

    @Schema(description = "链路追踪id")
    private String traceId;

    @Schema(description = "日志级别")
    private String level;

    @Schema(description = "日志内容关键字")
    private String content;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "游标，取上一页返回的 nextCursor")
    private String cursor;
}
