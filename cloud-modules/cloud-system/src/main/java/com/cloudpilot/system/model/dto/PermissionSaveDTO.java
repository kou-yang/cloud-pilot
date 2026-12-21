package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 权限保存参数
 */
@Data
@Schema(description = "权限保存参数")
public class PermissionSaveDTO {

    @Schema(description = "父权限id，顶级为0")
    private String parentId;

    @Schema(description = "权限名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "名称不能为空")
    private String name;

    @Schema(description = "权限标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "权限标识不能为空")
    private String code;

    @Schema(description = "资源类型：menu-菜单，button-按钮，api-接口，dataScope-数据权限",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "资源类型不能为空")
    private String type;

    @Schema(description = "排序值，越小越靠前")
    private Integer sort;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "接口路径")
    private String url;

    @Schema(description = "HTTP方法")
    private String method;

    @Schema(description = "扩展属性（JSON格式）")
    private String attrs;

    @Schema(description = "状态：true-启用，false-禁用")
    private Boolean status;

    @Schema(description = "备注")
    private String remark;
}
