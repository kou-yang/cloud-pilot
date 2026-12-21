package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 角色分配权限参数
 */
@Data
@Schema(description = "角色分配权限参数")
public class DistributePermissionDTO {

    @Schema(description = "资源类型：menu-菜单，button-按钮，api-接口，dataScope-数据权限",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "资源类型不能为空")
    private String type;

    @Schema(description = "角色id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "角色id不能为空")
    private String roleId;

    @Schema(description = "权限id集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "权限id集合不能为空")
    private List<String> permissionIds;
}
