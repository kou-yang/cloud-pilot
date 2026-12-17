package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户保存参数
 */
@Data
public class UserSaveDTO {

    @NotBlank(message = "账号不能为空")
    private String account;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "用户名不能为空")
    private String userName;

    private String phone;

    private Boolean gender;

    private String avatar;
}
