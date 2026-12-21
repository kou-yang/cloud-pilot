package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户更新参数
 */
@Data
@Schema(description = "用户更新参数")
public class UserUpdateDTO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "主键id不能为空")
    private String id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别")
    private Boolean gender;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "状态：true-启用，false-禁用")
    private Boolean status;
}
