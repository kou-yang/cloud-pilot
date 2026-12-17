package com.cloudpilot.system.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户更新参数
 */
@Data
public class UserUpdateDTO {

    @NotBlank(message = "主键id不能为空")
    private String id;

    private String account;

    private String userName;

    private String phone;

    private Boolean gender;

    private String avatar;

    private Boolean status;
}
