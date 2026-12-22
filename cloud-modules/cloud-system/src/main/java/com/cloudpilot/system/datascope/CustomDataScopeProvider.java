package com.cloudpilot.system.datascope;

import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.constant.DataScopeEnum;
import com.cloudpilot.common.data.provider.DataScopeProvider;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据权限提供者：从当前用户的 dataScope 类型权限中解析数据范围
 */
@Component
@RequiredArgsConstructor
public class CustomDataScopeProvider implements DataScopeProvider {

    private static final String DATA_SCOPE_TYPE = "dataScope";

    private final SysUserService userService;

    @Override
    public List<String> getPermissions() {
        List<SysPermission> dataScopes = userService.listUserPermissions(getCurrentUserId(), DATA_SCOPE_TYPE);
        if (CollectionUtils.isEmpty(dataScopes)) {
            return List.of(DataScopeEnum.SELF.getCode());
        }
        return CollStreamUtils.toDistinctList(dataScopes, SysPermission::getCode);
    }
}
