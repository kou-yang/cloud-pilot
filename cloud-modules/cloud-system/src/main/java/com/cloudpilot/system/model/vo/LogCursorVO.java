package com.cloudpilot.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 日志游标分页返回
 */
@Data
@Schema(description = "日志游标分页结果")
public class LogCursorVO {

    @Schema(description = "日志列表")
    private List<LogPageVO> logs;

    @Schema(description = "下一页游标")
    private String nextCursor;

    @Schema(description = "是否有更多数据")
    private Boolean hasMore;
}
