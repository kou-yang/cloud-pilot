package com.cloudpilot.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.cloudpilot.common.log.dto.SysLogDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.io.Serial;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * 系统操作日志
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_log")
@Schema(name = "SysLog", description = "操作日志")
public class SysLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * content / request_params 为 TEXT（65535 字节），按 UTF-8 字节截断避免写库失败
     */
    private static final int MAX_TEXT_BYTES = 60000;

    private static final int MAX_ERROR_LENGTH = 1000;

    @Schema(description = "id")
    @TableId
    private String id;

    @Schema(description = "trace_id")
    @TableField("trace_id")
    private String traceId;

    @Schema(description = "日志级别")
    @TableField("level")
    private String level;

    @Schema(description = "时间")
    @TableField("time")
    private LocalDateTime time;

    @Schema(description = "日志内容")
    @TableField("content")
    private String content;

    @Schema(description = "操作用户id")
    @TableField("user_id")
    private String userId;

    @Schema(description = "服务名称")
    @TableField("service")
    private String service;

    @Schema(description = "模块名称")
    @TableField("module")
    private String module;

    @Schema(description = "操作描述")
    @TableField("operation")
    private String operation;

    @Schema(description = "处理方法")
    @TableField("method")
    private String method;

    @Schema(description = "请求方式")
    @TableField("request_method")
    private String requestMethod;

    @Schema(description = "请求地址")
    @TableField("request_uri")
    private String requestUri;

    @Schema(description = "请求参数")
    @TableField("request_params")
    private String requestParams;

    @Schema(description = "耗时(毫秒)")
    @TableField("cost_time")
    private Long costTime;

    @Schema(description = "是否成功")
    @TableField("success")
    private Boolean success;

    @Schema(description = "错误信息")
    @TableField("error_msg")
    private String errorMsg;

    @Schema(description = "客户端IP")
    @TableField("ip")
    private String ip;

    /**
     * 由上报 DTO 转换并做长度截断
     */
    public static SysLog of(SysLogDTO dto) {
        if (dto == null) {
            return null;
        }
        SysLog log = new SysLog();
        BeanUtils.copyProperties(dto, log);
        log.setTime(dto.getTime() == null ? LocalDateTime.now() : dto.getTime());
        log.setContent(truncateByUtf8Bytes(dto.getContent(), MAX_TEXT_BYTES));
        log.setRequestParams(truncateByUtf8Bytes(dto.getRequestParams(), MAX_TEXT_BYTES));
        if (dto.getErrorMsg() != null && dto.getErrorMsg().length() > MAX_ERROR_LENGTH) {
            log.setErrorMsg(dto.getErrorMsg().substring(0, MAX_ERROR_LENGTH));
        }
        return log;
    }

    private static String truncateByUtf8Bytes(String value, int maxBytes) {
        if (value == null) {
            return null;
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length <= maxBytes) {
            return value;
        }
        return new String(bytes, 0, maxBytes, StandardCharsets.UTF_8);
    }
}
