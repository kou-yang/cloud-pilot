package com.cloudpilot.common.data.aspect;

import com.cloudpilot.common.data.annotation.DataScope;
import com.cloudpilot.common.data.context.DataScopeContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DataScopeAspectTest {

    private final DataScopeAspect aspect = new DataScopeAspect();
    private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
    private final DataScope dataScope = mock(DataScope.class);

    @AfterEach
    void tearDown() {
        DataScopeContext.clear();
    }

    @Test
    void shouldSetContextDuringProceedAndClearAfter() throws Throwable {
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            assertThat(DataScopeContext.get()).isSameAs(dataScope);
            return "result";
        });

        assertThat(aspect.doAround(joinPoint, dataScope)).isEqualTo("result");
        assertThat(DataScopeContext.get()).isNull();
    }

    @Test
    void shouldClearContextWhenProceedThrows() throws Throwable {
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        assertThatThrownBy(() -> aspect.doAround(joinPoint, dataScope))
                .isInstanceOf(IllegalStateException.class);
        assertThat(DataScopeContext.get()).isNull();
    }

    @Test
    void shouldRestorePreviousContextAfterNestedCall() throws Throwable {
        DataScope outer = mock(DataScope.class);
        DataScopeContext.set(outer);
        when(joinPoint.proceed()).thenAnswer(invocation -> {
            assertThat(DataScopeContext.get()).isSameAs(dataScope);
            return "result";
        });

        aspect.doAround(joinPoint, dataScope);
        assertThat(DataScopeContext.get()).isSameAs(outer);
    }
}
