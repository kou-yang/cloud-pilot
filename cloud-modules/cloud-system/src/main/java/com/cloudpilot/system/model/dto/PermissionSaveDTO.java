package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 权限保存参数
 */
@Data
public class PermissionSaveDTO {

    private String parentId;

    @NotBlank(message = "名称不能为空")
    private String name;

    @NotBlank(message = "权限标识不能为空")
    private String code;

    @NotBlank(message = "资源类型不能为空")
    private String type;

    private Integer sort;

    private String icon;

    private String url;

    private String method;

    private String attrs;

    private Boolean status;

    private String remark;
}
