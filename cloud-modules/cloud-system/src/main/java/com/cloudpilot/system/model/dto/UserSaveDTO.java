package com.cloudpilot.system.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户保存参数
 */
@Data
@Schema(description = "用户保存参数")
public class UserSaveDTO {

    @Schema(description = "账号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "账号不能为空")
    private String account;

    @Schema(description = "密码（明文，后端加密存储）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    private String password;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别")
    private Boolean gender;

    @Schema(description = "头像地址")
    private String avatar;
}
