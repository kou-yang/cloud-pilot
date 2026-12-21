package com.cloudpilot.system.model.dto;

import com.cloudpilot.common.data.model.request.CommonPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 角色分页查询参数
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色分页查询参数")
public class RolePageDTO extends CommonPageDTO {

    @Schema(description = "角色名称")
    private String name;

    @Schema(description = "角色编码")
    private String code;
}
