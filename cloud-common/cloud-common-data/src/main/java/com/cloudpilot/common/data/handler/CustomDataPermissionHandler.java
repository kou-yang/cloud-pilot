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
import org.springframework.util.ClassUtils;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MyBatis-Plus 数据权限处理器：优先根据 Mapper 方法或接口上的 @DataScope，其次根据 Service 方法写入上下文的 @DataScope，
 * 结合当前用户权限拼接 SQL 条件
 */
@RequiredArgsConstructor
public class CustomDataPermissionHandler implements MultiDataPermissionHandler {

    private static final String NO_PERMISSION_SQL = "1 = 0";

    /**
     * 分页插件生成的 count 语句后缀
     */
    private static final String COUNT_SUFFIX = "_mpCount";

    private final ObjectProvider<DataScopeProvider> providerProvider;

    /**
     * mappedStatementId -> 对应的 @DataScope 注解，避免每次查询重复反射
     */
    private final ConcurrentHashMap<String, Optional<DataScope>> dataScopeCache = new ConcurrentHashMap<>();

    @SneakyThrows
    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {
        // Mapper 方法/接口上的注解优先，未定义时回退到 Service 方法通过切面写入的上下文
        DataScope dataScope = findDataScope(mappedStatementId);
        if (dataScope == null) {
            dataScope = DataScopeContext.get();
        }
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

    private DataScope findDataScope(String mappedStatementId) {
        if (mappedStatementId == null) {
            return null;
        }
        String statementId = mappedStatementId.endsWith(COUNT_SUFFIX)
                ? mappedStatementId.substring(0, mappedStatementId.length() - COUNT_SUFFIX.length())
                : mappedStatementId;
        return dataScopeCache.computeIfAbsent(statementId, this::resolveDataScope).orElse(null);
    }

    private Optional<DataScope> resolveDataScope(String statementId) {
        int lastDot = statementId.lastIndexOf('.');
        if (lastDot <= 0 || lastDot == statementId.length() - 1) {
            return Optional.empty();
        }
        try {
            Class<?> mapperClass = ClassUtils.forName(statementId.substring(0, lastDot), null);
            String methodName = statementId.substring(lastDot + 1);
            for (Method method : mapperClass.getMethods()) {
                if (method.getName().equals(methodName)) {
                    // 方法上的注解优先于接口上的注解
                    DataScope dataScope = method.getAnnotation(DataScope.class);
                    if (dataScope != null) {
                        return Optional.of(dataScope);
                    }
                    break;
                }
            }
            return Optional.ofNullable(mapperClass.getAnnotation(DataScope.class));
        } catch (ClassNotFoundException | LinkageError e) {
            return Optional.empty();
        }
    }

    private String buildSqlSegment(String field, List<String> values) {
        if (CollectionUtils.isEmpty(values)) {
            return NO_PERMISSION_SQL;
        }
        return field + " IN " + CollStreamUtils.join(values, item -> "'" + item + "'", ",", "(", ")");
    }
}
