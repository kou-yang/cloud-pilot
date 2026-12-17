package com.cloudpilot.system.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限分页返回
 */
@Data
public class PermissionPageVO {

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

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
