package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 用户分配角色参数
 */
@Data
public class DistributeRoleDTO {

    @NotBlank(message = "用户id不能为空")
    private String userId;

    @NotEmpty(message = "角色id集合不能为空")
    private List<String> roleIds;
}
