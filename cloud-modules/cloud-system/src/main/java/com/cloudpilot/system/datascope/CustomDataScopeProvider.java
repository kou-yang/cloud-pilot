package com.cloudpilot.system.datascope;

import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.constant.DataScopeEnum;
import com.cloudpilot.common.data.provider.DataScopeProvider;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 数据权限提供者：直接从 Redis 登录会话中的权限标识解析数据范围，不查库
 */
@Component
public class CustomDataScopeProvider implements DataScopeProvider {

    private static final Set<String> DATA_SCOPE_CODES = Arrays.stream(DataScopeEnum.values())
            .map(DataScopeEnum::getCode)
            .collect(Collectors.toSet());

    @Override
    public List<String> getPermissions() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null || CollectionUtils.isEmpty(loginUser.getPermissions())) {
            return List.of(DataScopeEnum.SELF.getCode());
        }
        List<String> dataScopes = CollStreamUtils.filterThenToList(
                loginUser.getPermissions(), DATA_SCOPE_CODES::contains, Function.identity());
        return dataScopes.isEmpty() ? List.of(DataScopeEnum.SELF.getCode()) : dataScopes;
    }
}
