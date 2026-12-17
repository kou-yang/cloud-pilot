package com.cloudpilot.system.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户详情返回
 */
@Data
public class UserDetailVO {

    private String id;

    private String account;

    private String userName;

    private String phone;

    private Boolean gender;

    private String avatar;

    private Boolean status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
