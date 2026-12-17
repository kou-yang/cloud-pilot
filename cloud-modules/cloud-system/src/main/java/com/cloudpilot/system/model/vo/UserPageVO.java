package com.cloudpilot.system.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户分页返回
 */
@Data
public class UserPageVO {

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
