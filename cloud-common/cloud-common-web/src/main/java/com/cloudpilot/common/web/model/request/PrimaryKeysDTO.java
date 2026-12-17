package com.cloudpilot.common.web.model.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 主键集合请求
 */
public record PrimaryKeysDTO(@NotEmpty(message = "主键id不能为空") List<String> ids) {
}
