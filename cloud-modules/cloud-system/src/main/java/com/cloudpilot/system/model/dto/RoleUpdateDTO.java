package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 角色更新参数
 */
@Data
public class RoleUpdateDTO {

    @NotBlank(message = "主键id不能为空")
    private String id;

    private String name;

    private String code;

    private String remark;
}
