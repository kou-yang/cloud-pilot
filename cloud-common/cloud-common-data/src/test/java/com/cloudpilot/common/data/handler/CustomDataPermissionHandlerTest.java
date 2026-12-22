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

    private final ObjectProvider<DataScopeProvider> providerProvider = mock(ObjectProvider.class);
    private final DataScopeProvider provider = mock(DataScopeProvider.class);
    private final DataScope dataScope = mock(DataScope.class);
    private final CustomDataPermissionHandler handler = new CustomDataPermissionHandler(providerProvider);
    private final Table table = new Table("sys_user");

    @BeforeEach
    void setUp() {
        when(dataScope.tableName()).thenReturn("sys_user");
        when(dataScope.departField()).thenReturn("depart_id");
        when(dataScope.userField()).thenReturn("create_by");
        when(providerProvider.getIfAvailable()).thenReturn(provider);
        DataScopeContext.set(dataScope);
    }

    @AfterEach
    void tearDown() {
        DataScopeContext.clear();
    }

    @Test
    void shouldReturnNullWithoutDataScopeContext() {
        DataScopeContext.clear();

        assertThat(handler.getSqlSegment(table, null, "ms")).isNull();
    }

    @Test
    void shouldReturnNullWhenTableMismatch() {
        assertThat(handler.getSqlSegment(new Table("other_table"), null, "ms")).isNull();
    }

    @Test
    void shouldReturnNullWhenProviderMissing() {
        when(providerProvider.getIfAvailable()).thenReturn(null);

        assertThat(handler.getSqlSegment(table, null, "ms")).isNull();
    }

    @Test
    void shouldReturnNullWhenAdmin() {
        when(provider.isAdmin()).thenReturn(true);

        assertThat(handler.getSqlSegment(table, null, "ms")).isNull();
    }

    @Test
    void shouldReturnNullWhenAllPermission() {
        when(provider.getPermissions()).thenReturn(List.of("all"));

        assertThat(handler.getSqlSegment(table, null, "ms")).isNull();
    }

    @Test
    void shouldAppendDepartChildrenCondition() {
        when(provider.getPermissions()).thenReturn(List.of("depart_children"));
        when(provider.getDepartIdsAndChildren()).thenReturn(List.of("1", "2"));

        assertThat(normalize(handler.getSqlSegment(table, null, "ms"))).isEqualTo("depart_idIN('1','2')");
    }

    @Test
    void shouldAppendDepartCondition() {
        when(provider.getPermissions()).thenReturn(List.of("depart"));
        when(provider.getDepartIds()).thenReturn(List.of("10"));

        assertThat(normalize(handler.getSqlSegment(table, null, "ms"))).isEqualTo("depart_idIN('10')");
    }

    @Test
    void shouldAppendSelfCondition() {
        when(provider.getPermissions()).thenReturn(List.of("self"));
        when(provider.getCurrentUserId()).thenReturn("u1");

        assertThat(normalize(handler.getSqlSegment(table, null, "ms"))).isEqualTo("create_by='u1'");
    }

    @Test
    void shouldDenyAllWhenNoPermissionOrEmptyDepart() {
        when(provider.getPermissions()).thenReturn(List.of());

        assertThat(normalize(handler.getSqlSegment(table, null, "ms"))).isEqualTo("1=0");

        when(provider.getPermissions()).thenReturn(List.of("depart"));
        when(provider.getDepartIds()).thenReturn(List.of());

        assertThat(normalize(handler.getSqlSegment(table, null, "ms"))).isEqualTo("1=0");
    }

    private String normalize(Expression expression) {
        assertThat(expression).isNotNull();
        return expression.toString().replaceAll("\\s", "");
    }
}
