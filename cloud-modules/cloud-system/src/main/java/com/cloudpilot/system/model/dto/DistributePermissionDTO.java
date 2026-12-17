package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 角色分配权限参数
 */
@Data
public class DistributePermissionDTO {

    @NotBlank(message = "资源类型不能为空")
    private String type;

    @NotBlank(message = "角色id不能为空")
    private String roleId;

    @NotEmpty(message = "权限id集合不能为空")
    private List<String> permissionIds;
}
