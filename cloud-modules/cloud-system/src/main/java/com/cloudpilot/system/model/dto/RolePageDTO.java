package com.cloudpilot.system.model.dto;

import com.cloudpilot.common.data.model.request.CommonPageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 角色分页查询参数
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RolePageDTO extends CommonPageDTO {

    private String name;

    private String code;
}
