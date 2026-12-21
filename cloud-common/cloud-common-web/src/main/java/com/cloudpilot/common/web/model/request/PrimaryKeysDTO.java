package com.cloudpilot.common.web.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 主键集合请求
 *
 * @param ids 主键id集合
 */
@Schema(description = "主键集合请求")
public record PrimaryKeysDTO(@Schema(description = "主键id集合", requiredMode = Schema.RequiredMode.REQUIRED)
                             @NotEmpty(message = "主键id不能为空") List<String> ids) {
}
