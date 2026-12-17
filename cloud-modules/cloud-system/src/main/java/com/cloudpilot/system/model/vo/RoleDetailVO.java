package com.cloudpilot.system.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色详情返回
 */
@Data
public class RoleDetailVO {

    private String id;

    private String name;

    private String code;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
