package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 用户分配角色参数
 */
@Data
@Schema(description = "用户分配角色参数")
public class DistributeRoleDTO {

    @Schema(description = "用户id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户id不能为空")
    private String userId;

    @Schema(description = "角色id集合", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "角色id集合不能为空")
    private List<String> roleIds;
}
