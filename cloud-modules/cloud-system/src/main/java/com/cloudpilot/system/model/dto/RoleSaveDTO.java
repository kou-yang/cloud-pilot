package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 角色保存参数
 */
@Data
public class RoleSaveDTO {

    @NotBlank(message = "名称不能为空")
    private String name;

    @NotBlank(message = "编码不能为空")
    private String code;

    private String remark;
}
