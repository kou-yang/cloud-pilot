package com.cloudpilot.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限详情返回
 */
@Data
@Schema(description = "权限详情")
public class PermissionDetailVO {

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "父权限id，顶级为0")
    private String parentId;

    @Schema(description = "权限名称")
    private String name;

    @Schema(description = "权限标识")
    private String code;

    @Schema(description = "资源类型：menu-菜单，button-按钮，api-接口，dataScope-数据权限")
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

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
