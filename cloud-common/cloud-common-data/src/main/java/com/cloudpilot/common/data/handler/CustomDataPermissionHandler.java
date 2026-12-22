package com.cloudpilot.common.data.handler;

import com.baomidou.mybatisplus.extension.plugins.handler.MultiDataPermissionHandler;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.annotation.DataScope;
import com.cloudpilot.common.data.constant.DataScopeEnum;
import com.cloudpilot.common.data.context.DataScopeContext;
import com.cloudpilot.common.data.provider.DataScopeProvider;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;
import java.util.Objects;

/**
 * MyBatis-Plus 数据权限处理器：根据方法上的 @DataScope 与当前用户权限拼接 SQL 条件
 */
@RequiredArgsConstructor
public class CustomDataPermissionHandler implements MultiDataPermissionHandler {

    private static final String NO_PERMISSION_SQL = "1 = 0";

    private final ObjectProvider<DataScopeProvider> providerProvider;

    @SneakyThrows
    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {
        DataScope dataScope = DataScopeContext.get();
        // 无注解或该表不需要数据权限控制，不追加条件
        if (dataScope == null || !Objects.equals(table.getFullyQualifiedName(), dataScope.tableName())) {
            return null;
        }
        DataScopeProvider provider = providerProvider.getIfAvailable();
        if (provider == null || provider.isAdmin()) {
            return null;
        }
        String departField = dataScope.departField();
        String userField = dataScope.userField();
        List<String> permissions = provider.getPermissions();
        if (CollectionUtils.isEmpty(permissions)) {
            return CCJSqlParserUtil.parseCondExpression(NO_PERMISSION_SQL);
        }
        // 所有数据权限
        if (permissions.contains(DataScopeEnum.ALL.getCode())) {
            return null;
        }
        // 本部门及以下数据权限
        if (permissions.contains(DataScopeEnum.DEPART_CHILDREN.getCode())) {
            return CCJSqlParserUtil.parseCondExpression(buildSqlSegment(departField, provider.getDepartIdsAndChildren()));
        }
        // 本部门数据权限
        if (permissions.contains(DataScopeEnum.DEPART.getCode())) {
            return CCJSqlParserUtil.parseCondExpression(buildSqlSegment(departField, provider.getDepartIds()));
        }
        // 个人数据权限
        if (permissions.contains(DataScopeEnum.SELF.getCode())) {
            return CCJSqlParserUtil.parseCondExpression(userField + " = '" + provider.getCurrentUserId() + "'");
        }
        return CCJSqlParserUtil.parseCondExpression(NO_PERMISSION_SQL);
    }

    private String buildSqlSegment(String field, List<String> values) {
        if (CollectionUtils.isEmpty(values)) {
            return NO_PERMISSION_SQL;
        }
        return field + " IN " + CollStreamUtils.join(values, item -> "'" + item + "'", ",", "(", ")");
    }
}
