package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 角色更新参数
 */
@Data
@Schema(description = "角色更新参数")
public class RoleUpdateDTO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "主键id不能为空")
    private String id;

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色编码")
    private String code;

    @Schema(description = "备注")
    private String remark;
}
