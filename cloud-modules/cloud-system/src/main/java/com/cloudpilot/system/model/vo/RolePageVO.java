package com.cloudpilot.system.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色分页返回
 */
@Data
public class RolePageVO {

    private String id;

    private String name;

    private String code;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
