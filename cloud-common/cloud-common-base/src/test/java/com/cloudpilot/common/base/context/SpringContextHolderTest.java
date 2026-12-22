package com.cloudpilot.common.base.context;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SpringContextHolderTest {

    @AfterEach
    void tearDown() {
        new SpringContextHolder().setApplicationContext(null);
    }

    @Test
    void shouldDelegateToApplicationContext() {
        ApplicationContext context = mock(ApplicationContext.class);
        when(context.getBean(String.class)).thenReturn("bean");
        when(context.getBean("demo", String.class)).thenReturn("named-bean");
        when(context.containsBean("demo")).thenReturn(true);
        new SpringContextHolder().setApplicationContext(context);

        assertThat(SpringContextHolder.getBean(String.class)).isEqualTo("bean");
        assertThat(SpringContextHolder.getBean("demo", String.class)).isEqualTo("named-bean");
        assertThat(SpringContextHolder.containsBean("demo")).isTrue();
    }

    @Test
    void shouldThrowWhenContextNotInitialized() {
        new SpringContextHolder().setApplicationContext(null);

        assertThatThrownBy(() -> SpringContextHolder.getBean(String.class))
                .isInstanceOf(IllegalStateException.class);
    }
}
