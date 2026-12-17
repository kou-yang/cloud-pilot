package com.cloudpilot.common.web.model.request;

import jakarta.validation.constraints.NotBlank;

/**
 * 主键请求
 */
public record PrimaryKeyDTO(@NotBlank(message = "主键id不能为空") String id) {
}
