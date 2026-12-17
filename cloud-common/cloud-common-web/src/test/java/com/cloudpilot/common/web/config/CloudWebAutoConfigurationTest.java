package com.cloudpilot.common.web.config;

import com.cloudpilot.common.web.advice.GlobalResponseBodyAdvice;
import com.cloudpilot.common.web.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class CloudWebAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class, CloudWebAutoConfiguration.class));

    @Test
    void shouldRegisterWebAutoConfigurationBeans() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            assertThat(context).hasSingleBean(GlobalResponseBodyAdvice.class);
        });
    }
}
