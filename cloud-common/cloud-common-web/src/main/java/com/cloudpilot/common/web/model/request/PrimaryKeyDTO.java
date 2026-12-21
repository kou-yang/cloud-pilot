package com.cloudpilot.common.web.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 主键请求
 *
 * @param id 主键id
 */
@Schema(description = "主键请求")
public record PrimaryKeyDTO(@Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
                            @NotBlank(message = "主键id不能为空") String id) {
}
