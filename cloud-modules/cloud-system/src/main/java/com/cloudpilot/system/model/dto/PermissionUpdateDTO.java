package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 权限更新参数
 */
@Data
public class PermissionUpdateDTO {

    @NotBlank(message = "主键id不能为空")
    private String id;

    private String parentId;

    private String name;

    private String code;

    private String type;

    private Integer sort;

    private String icon;

    private String url;

    private String method;

    private String attrs;

    private Boolean status;

    private String remark;
}
