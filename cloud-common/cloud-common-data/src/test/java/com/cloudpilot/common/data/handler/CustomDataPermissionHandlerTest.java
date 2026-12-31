package com.cloudpilot.common.data.handler;

import com.cloudpilot.common.data.annotation.DataScope;
import com.cloudpilot.common.data.context.DataScopeContext;
import com.cloudpilot.common.data.provider.DataScopeProvider;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.schema.Table;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomDataPermissionHandlerTest {

    @DataScope(tableName = "sys_user")
    interface MethodLevelMapper {
        void selectPage();

        void selectNoAnnotation();
    }

    @DataScope(tableName = "sys_user", departField = "d_id", userField = "u_id")
    interface ClassLevelMapper {
        void selectList();
    }

    interface NoAnnotationMapper {
        void selectList();
    }

    private static final String METHOD_ID = MethodLevelMapper.class.getName() + ".selectPage";

    private final ObjectProvider<DataScopeProvider> providerProvider = mock(ObjectProvider.class);
    private final DataScopeProvider provider = mock(DataScopeProvider.class);
    private final DataScope contextDataScope = mock(DataScope.class);
    private final CustomDataPermissionHandler handler = new CustomDataPermissionHandler(providerProvider);
    private final Table table = new Table("sys_user");

    @BeforeEach
    void setUp() {
        when(providerProvider.getIfAvailable()).thenReturn(provider);
    }

    @AfterEach
    void tearDown() {
        DataScopeContext.clear();
    }

    @Test
    void shouldReturnNullWithoutDataScopeAnnotation() {
        assertThat(handler.getSqlSegment(table, null, NoAnnotationMapper.class.getName() + ".selectList")).isNull();
    }

    @Test
    void shouldFallbackToClassLevelAnnotationWhenMethodHasNone() {
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        String statementId = MethodLevelMapper.class.getName() + ".selectNoAnnotation";
        assertThat(normalize(handler.getSqlSegment(table, null, statementId))).isEqualTo("create_by='u1'");
    }

    @Test
    void shouldReturnNullWhenStatementIdUnknownOrInvalid() {
        assertThat(handler.getSqlSegment(table, null, "not.exist.Mapper.selectList")).isNull();
        assertThat(handler.getSqlSegment(table, null, "invalid")).isNull();
        assertThat(handler.getSqlSegment(table, null, null)).isNull();
    }

    @Test
    void shouldReturnNullWhenTableMismatch() {
        assertThat(handler.getSqlSegment(new Table("other_table"), null, METHOD_ID)).isNull();
    }

    @Test
    void shouldReturnNullWhenProviderMissing() {
        when(providerProvider.getIfAvailable()).thenReturn(null);

        assertThat(handler.getSqlSegment(table, null, METHOD_ID)).isNull();
    }

    @Test
    void shouldReturnNullWhenAdmin() {
        when(provider.isAdmin()).thenReturn(true);

        assertThat(handler.getSqlSegment(table, null, METHOD_ID)).isNull();
    }

    @Test
    void shouldReturnNullWhenAllPermission() {
        when(provider.getPermissions()).thenReturn(List.of("all"));

        assertThat(handler.getSqlSegment(table, null, METHOD_ID)).isNull();
    }

    @Test
    void shouldAppendDepartChildrenCondition() {
        when(provider.getPermissions()).thenReturn(List.of("depart_children"));
        when(provider.getDepartIdsAndChildren()).thenReturn(List.of("1", "2"));

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("depart_idIN('1','2')");
    }

    @Test
    void shouldAppendDepartCondition() {
        when(provider.getPermissions()).thenReturn(List.of("depart"));
        when(provider.getDepartIds()).thenReturn(List.of("10"));

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("depart_idIN('10')");
    }

    @Test
    void shouldAppendSelfCondition() {
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("create_by='u1'");
    }

    @Test
    void shouldDenyAllWhenNoPermissionOrEmptyDepart() {
        when(provider.getPermissions()).thenReturn(List.of());

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("1=0");

        when(provider.getPermissions()).thenReturn(List.of("depart"));
        when(provider.getDepartIds()).thenReturn(List.of());

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("1=0");
    }

    @Test
    void shouldUseClassLevelAnnotationWhenMethodHasNone() {
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        String statementId = ClassLevelMapper.class.getName() + ".selectList";
        assertThat(normalize(handler.getSqlSegment(table, null, statementId))).isEqualTo("u_id='u1'");
    }

    @Test
    void shouldResolveAnnotationWhenPaginationCountIdHasSuffix() {
        when(provider.getPermissions()).thenReturn(List.of("depart"));
        when(provider.getDepartIds()).thenReturn(List.of("10"));

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID + "_mpCount"))).isEqualTo("depart_idIN('10')");
    }

    @Test
    void shouldFallbackToContextWhenMapperHasNoAnnotation() {
        when(contextDataScope.tableName()).thenReturn("sys_user");
        when(contextDataScope.departField()).thenReturn("depart_id");
        when(contextDataScope.userField()).thenReturn("create_by");
        DataScopeContext.set(contextDataScope);
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        // BaseMapper 通用方法没有业务 Mapper 注解，回退到 Service 方法写入的上下文
        String statementId = "com.baomidou.mybatisplus.core.mapper.BaseMapper.selectList";
        assertThat(normalize(handler.getSqlSegment(table, null, statementId))).isEqualTo("create_by='u1'");
    }

    @Test
    void shouldPreferMapperAnnotationOverContext() {
        when(contextDataScope.tableName()).thenReturn("other_table");
        DataScopeContext.set(contextDataScope);
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        assertThat(normalize(handler.getSqlSegment(table, null, METHOD_ID))).isEqualTo("create_by='u1'");
        assertThat(handler.getSqlSegment(new Table("other_table"), null, METHOD_ID)).isNull();
    }

    private String normalize(Expression expression) {
        assertThat(expression).isNotNull();
        return expression.toString().replaceAll("\\s", "");
    }
}
